package mikhail.shell.test.jni

fun main() {
    val math = MathLibrary()
    while(true) {
        print("a is ")
        val a = readln().toFloatOrNull()?: break
        print("b is ")
        val b = readln().toFloatOrNull()?: break
        val c = math.sum(a, b)
        println("$a + $b = $c")
    }
}