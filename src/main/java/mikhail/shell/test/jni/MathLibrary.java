package mikhail.shell.test.jni;

public class MathLibrary {
    static {
        System.loadLibrary("math-lib");
    }
    public native float sum(float a, float b);
}
