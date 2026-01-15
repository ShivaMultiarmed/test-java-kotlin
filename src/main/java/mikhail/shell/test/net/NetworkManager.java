package mikhail.shell.test.net;

import kotlin.text.StringsKt;
import org.apache.sshd.client.SshClient;
import org.apache.sshd.client.channel.ChannelShell;
import org.apache.sshd.client.channel.ClientChannelEvent;
import org.apache.sshd.client.kex.DHGClient;
import org.apache.sshd.client.session.ClientSession;
import org.apache.sshd.common.cipher.BuiltinCiphers;
import org.apache.sshd.common.kex.BuiltinDHFactories;
import org.apache.sshd.common.mac.BuiltinMacs;
import org.snmp4j.CommunityTarget;
import org.snmp4j.PDU;
import org.snmp4j.Snmp;
import org.snmp4j.TransportMapping;
import org.snmp4j.event.ResponseEvent;
import org.snmp4j.fluent.TargetBuilder;
import org.snmp4j.smi.*;
import org.snmp4j.transport.DefaultUdpTransportMapping;

import java.io.*;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class NetworkManager implements AutoCloseable {
    private final SshClient sshClient = SshClient.setUpDefaultClient();
    private ClientSession sshSession;
    private Snmp snmpClient;
    private CommunityTarget<UdpAddress> snmpTarget;
    private TransportMapping<UdpAddress> udpSnmpTransport = new DefaultUdpTransportMapping();

    public NetworkManager() throws IOException {
        configureSshClient();
        configureSnmpClient();
        connect();
    }

    private void configureSshClient() {
        sshClient.setCipherFactories(
                List.of(
                        BuiltinCiphers.aes128cbc,
                        BuiltinCiphers.aes192cbc,
                        BuiltinCiphers.aes256cbc,
                        BuiltinCiphers.tripledescbc
                )
        );
        sshClient.setMacFactories(
                List.of(
                        BuiltinMacs.hmacsha1,
                        BuiltinMacs.hmacsha196,
                        BuiltinMacs.hmacmd5,
                        BuiltinMacs.hmacmd596
                )
        );
        sshClient.setKeyExchangeFactories(
                List.of(DHGClient.newFactory(BuiltinDHFactories.dhg1))
        );
        //SecurityUtils.setAPrioriDisabledProvider("", false);
    }

    private void configureSnmpClient() throws IOException {
        snmpClient = new Snmp(udpSnmpTransport);
        udpSnmpTransport.listen();
        snmpTarget = new CommunityTarget<>();
        snmpTarget.setAddress(new UdpAddress(InetAddress.getByName("192.168.232.129"), 161));
        snmpTarget.setVersion(TargetBuilder.SnmpVersion.v2c.getVersion());
        snmpTarget.setCommunity(new OctetString("qwerty"));
        snmpTarget.setTimeout(5000);
    }

    public void connect() throws IOException {
        sshClient.start();
        sshSession = sshClient.connect("admin", "192.168.232.129", 22)
                .verify()
                .getSession();
        sshSession.addPasswordIdentity("qwerty");
        sshSession.auth().verify();
    }

    public void disconnect() throws IOException {
        sshSession.disconnect(0, "");
        sshClient.stop();
    }

    public String sendRequest(final BashRequest bashRequest) throws IOException { // TODO: change the command
        final String commands = bashRequest.commands();
        try (
                final ChannelShell channelShell = sshSession.createShellChannel();
                final PipedInputStream pipedInputStream = new PipedInputStream();
                final PipedOutputStream pipedOutputStream = new PipedOutputStream(pipedInputStream);
                final OutputStream outputStream = new ByteArrayOutputStream()
        ) {
            channelShell.setIn(pipedInputStream);
            channelShell.setOut(outputStream);

            channelShell.open().verify(5000);

            pipedOutputStream.write(StringsKt.trimIndent(commands).getBytes(StandardCharsets.UTF_8));
            pipedOutputStream.flush();

            channelShell.waitFor(List.of(ClientChannelEvent.CLOSED), 3000);
            final String response = outputStream.toString();
            return response;
        }
    }

    public String sendRequest(final SnmpRequest request) throws IOException {
        final PDU requestPdu = request.pdu();
        final ResponseEvent<UdpAddress> responseEvent;
        if (requestPdu.getType() == PDU.GET) {
            responseEvent = snmpClient.get(requestPdu, snmpTarget);
        } else {
            responseEvent = snmpClient.set(requestPdu, snmpTarget);
        }
        final PDU responsePdu = responseEvent.getResponse();
        if (responsePdu == null) {
            return null;
        }
        return responsePdu.get(0).getVariable().toString();
    }

    @Override
    public void close() throws Exception {
        udpSnmpTransport.close();
        disconnect();
    }

    public interface Request {
    }

    public interface SnmpRequest extends Request {
        PDU pdu();
    }

    public static class GetSysInfo implements SnmpRequest {

        private GetSysInfo() {
        }

        @Override
        public PDU pdu() {
            final PDU pdu = new PDU();
            pdu.add(new VariableBinding(new OID("1.3.6.1.2.1.1.1.0")));
            pdu.setType(PDU.GET);
            return pdu;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private Builder() {
            }

            public GetSysInfo build() {
                return new GetSysInfo();
            }
        }
    }

    public static class IpSettingSnmpRequest implements SnmpRequest {
        private final String inter, ip, mask;

        private IpSettingSnmpRequest(
                final String inter,
                final String ip,
                final String mask
        ) {
            this.inter = inter;
            this.ip = ip;
            this.mask = mask;
        }

        @Override
        public PDU pdu() {
            final PDU pdu = new PDU();
            if (ip != null) {
                pdu.add(
                        new VariableBinding(
                                new OID("1.3.6.1.2.1.4.20.1.1.192.168.193.1"),
                                new IpAddress("172.16.130.1")
                        )
                );
            }
            pdu.setType(PDU.SET);
            return pdu;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private Builder() {
            }

            String inter, ip, mask;

            public Builder inter(String inter) {
                this.inter = inter;
                return this;
            }

            public Builder ip(String ip) {
                this.ip = ip;
                return this;
            }

            public Builder mask(String mask) {
                this.mask = mask;
                return this;
            }

            public IpSettingSnmpRequest build() {
                return new IpSettingSnmpRequest(inter, ip, mask);
            }
        }
    }

    public interface BashRequest extends Request {
        String commands();
    }

    public static class IpSettingBashRequest implements BashRequest {
        private final String inter, ip, mask;

        private IpSettingBashRequest(
                final String inter,
                final String ip,
                final String mask
        ) {
            this.inter = inter;
            this.ip = ip;
            this.mask = mask;
        }

        @Override
        public String commands() {
            return String.format("""
                    enable
                    configure terminal
                    interface %1$s
                    ip address %2$s %3$s
                    exit
                    exit
                    """, inter, ip, mask);
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private Builder() {
            }

            String inter, ip, mask;

            public Builder inter(String inter) {
                this.inter = inter;
                return this;
            }

            public Builder ip(String ip) {
                this.ip = ip;
                return this;
            }

            public Builder mask(String mask) {
                this.mask = mask;
                return this;
            }

            public IpSettingBashRequest build() {
                if (inter == null || ip == null || mask == null) {
                    throw new IllegalArgumentException("None of the params may be null");
                }
                return new IpSettingBashRequest(inter, ip, mask);
            }
        }
    }


    static void main() throws IOException {
        try (final NetworkManager manager = new NetworkManager()) {
//            final String response = manager.sendRequest(
//                    IpSettingBashRequest.builder()
//                            .inter("fa0/1")
//                            .ip("192.168.193.1")
//                            .mask("255.255.255.128")
//                            .build()
//            );
//            System.out.println(response);
            final String response = manager.sendRequest(
                    IpSettingSnmpRequest.builder()
                            .ip("192.168.193.1")
                            .build()
            );
            System.out.println(response);
//            final String response = manager.sendRequest(
//                    GetSysInfo.builder().build()
//            );
//            System.out.println(response);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
