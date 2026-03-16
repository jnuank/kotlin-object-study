package study

/**
 * companion object を持つクラス。
 *
 * Kotlin の companion object はバイトコード上では
 *   MyClassWithCompanion$Companion という名前の内部クラスのシングルトンインスタンスになる。
 * MyClassWithCompanion クラスには static フィールド `Companion` としてそのインスタンスが保持される。
 *
 * そのため mockkObject(MyClassWithCompanion) ではなく
 * mockkObject(MyClassWithCompanion.Companion) でモックできる。
 */
class MyClassWithCompanion {
    companion object {
        fun greet(name: String): String = "Hello, $name! (from companion)"
        fun add(a: Int, b: Int): Int = a + b
    }
}

/**
 * @JvmStatic を使った companion object。
 *
 * @JvmStatic を付けると、Java 側から見て本物の static メソッドが生成される。
 * この場合 mockkStatic でもモックできるようになる（バイトコード上で static になるため）。
 */
class MyClassWithJvmStatic {
    companion object {
        @JvmStatic
        fun greet(name: String): String = "Hello, $name! (from @JvmStatic companion)"
    }
}

/**
 * Kotlin の object 宣言（シングルトン）。
 *
 * companion object とは独立したトップレベルのシングルトンで、
 * バイトコード上では INSTANCE という static フィールドを持つクラスになる。
 * mockkObject(MyObject) でモックできる。
 */
object MyObject {
    fun greet(name: String): String = "Hello, $name! (from object)"
}
