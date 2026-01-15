package mikhail.shell.test.concurrency;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.*;
import java.util.stream.Stream;

public final class Dummy {
    private static final Random random = new Random();

    public static String send(String request) throws InterruptedException {
        final long time = random.nextInt(1000, 3000);
        Thread.sleep(time);
        final boolean isSuccessful = random.nextInt(0, 100) > 10;
        if (!isSuccessful) {
            throw new RuntimeException("Not successful request");
        }
        return "Echo: " + request;
    }

    private static final class Box {
        private final StableValue<Object> content = StableValue.of();

        public Box() {}

        public Box(final Object content) {
            put(content);
        }

        public void put(final Object content) {
            this.content.setOrThrow(content);
        }

        public Object get() {
            return content.orElseSet(() -> null);
        }
    }

    private static final class SuccessFilteringJoiner<T> implements StructuredTaskScope.Joiner<T, Stream<StructuredTaskScope.Subtask<? extends T>>> {
        private final Queue<StructuredTaskScope.Subtask<? extends T>> queue = new ConcurrentLinkedQueue<>();

        @Override
        public boolean onComplete(StructuredTaskScope.Subtask<? extends T> subtask) {
            if (subtask.state() == StructuredTaskScope.Subtask.State.SUCCESS) {
                queue.add(subtask);
            }
            return false;
        }

        @Override
        public Stream<StructuredTaskScope.Subtask<? extends T>> result() throws Throwable {
            return queue.stream();
        }
    }

    //    static void main() {
//        final var joiner = new SuccessFilteringJoiner<String>();
//        try (final var scope = StructuredTaskScope.open(joiner)) {
//            for (int i = 0; i < 10; i++) {
//                final int requestIndex = i;
//                final String request = "Message " + requestIndex;
//                scope.fork(
//                        () -> {
//                            String message;
//                            try {
//                                final Instant start = Instant.now();
//                                final String response = send(request);
//                                final Instant end = Instant.now();
//                                final Duration duration = Duration.between(start, end);
//                                final double secs = (double) duration.getNano() / 1_000_000_000L;
//                                message = "Request #" + requestIndex + " executed for " + secs + "s" + "\n"
//                                        + "The response is: " + response;
//                            } catch (final Exception e) {
//                                message = "Request #" + requestIndex + " failed: " + e.getMessage();
//                                if (e instanceof RuntimeException) {
//                                    throw e;
//                                }
//                            }
//                            return message;
//                        }
//                );
//            }
//            final Object result = scope.join();
//            if (result instanceof Stream<?>) {
//                final var stream = (Stream<StructuredTaskScope.Subtask<? extends Object>>) result;
//                stream.map(task -> task.get())
//                        .filter(String.class::isInstance)
//                        .forEach(System.out::println);
//                stream.close();
//            }
//
//            System.out.println(result);
//        } catch (final Exception e) {
//            System.out.println("Some error occurred: " + e.getMessage());
//        }
//    }
//    static void main() {
//        final ExecutorService executor = Executors.newFixedThreadPool(2);
//        final ScopedValue<Float> scopedUSD = ScopedValue.newInstance();
//        final float usd = 80.5f;
//        final ThreadLocal<Float> threadLocalUSD = ThreadLocal.withInitial(() -> usd);
//        final List<Float> sumsInRub = List.of(54.0f, 76f, 65f);
//        ScopedValue.where(scopedUSD, usd).run(
//                () -> {
//                    final float cur = scopedUSD.get();
//                    sumsInRub.forEach(
//                            sum -> executor.execute(
//                                    () -> System.out.println(sum * cur)
//                            )
//                    );
//                }
//        );
//        threadLocalUSD.remove();
//        executor.close();
//    }

    static void main () {
        final Box box = new Box();
        box.put("Some information sheet");
        Object content = box.get();
        System.out.println(content);
        box.put("Some other information sheet");
        content = box.get();
        System.out.println(content);
    }

    private static <T extends Number> List<T> init(final int n) {
        return new ArrayList<>(n);
    }

    private static sealed interface Option {
        static enum Size implements Option {
            SMALL, LARGE
        }

        static enum Shining implements Option {
            DARK, LIGHT
        }
    }

    private static void a() {
        final Option a = Option.Size.SMALL;
        switch (a) {
            case Option.Size size -> System.out.println(size + " is a size.");
            case Option.Shining shining -> System.out.println(shining + " is a shining");
        }
    }
}
