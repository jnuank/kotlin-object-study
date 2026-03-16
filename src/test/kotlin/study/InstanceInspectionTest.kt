package study

import kotlin.test.Test
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * companion object / object / 拡張関数がバイトコード上でどういうインスタンスになるかを
 * リフレクションで調べる。
 *
 * 実行結果の println を読むと構造が分かる。
 */
class InstanceInspectionTest {

    @Test
    fun `companion object はどのクラスのインスタンスか`() {
        val companion = MyClassWithCompanion.Companion

        println("=== companion object ===")
        println("companion の型  : ${companion::class.qualifiedName}")
        println("companion の Java クラス: ${companion.javaClass.name}")
        println("companion は MyClassWithCompanion のインスタンス?: ${companion is MyClassWithCompanion}")

        // companion object は MyClassWithCompanion$Companion というネストクラスのインスタンス
        assertTrue(companion.javaClass.name.endsWith("\$Companion"))
    }

    @Test
    fun `companion object は常に同一インスタンスである`() {
        val a = MyClassWithCompanion.Companion
        val b = MyClassWithCompanion.Companion

        println("=== companion object シングルトン確認 ===")
        println("a === b : ${a === b}")

        // companion object はシングルトン
        assertSame(a, b)
    }

    @Test
    fun `object 宣言はどのクラスのインスタンスか`() {
        val obj = MyObject

        println("=== object 宣言 ===")
        println("obj の型  : ${obj::class.qualifiedName}")
        println("obj の Java クラス: ${obj.javaClass.name}")

        // Java クラス名は study.MyObject
        assertTrue(obj.javaClass.name == "study.MyObject")
    }

    @Test
    fun `object 宣言の INSTANCE フィールドを確認する`() {
        // バイトコード上では static フィールド INSTANCE にシングルトンが格納される
        val instanceField = MyObject::class.java.getDeclaredField("INSTANCE")

        println("=== object の INSTANCE static フィールド ===")
        println("フィールド名: ${instanceField.name}")
        println("フィールド型: ${instanceField.type.name}")
        println("フィールドの値 === MyObject: ${instanceField.get(null) === MyObject}")

        assertSame(MyObject, instanceField.get(null))
    }

    @Test
    fun `companion object の Companion static フィールドを確認する`() {
        // バイトコード上では MyClassWithCompanion に static フィールド Companion がある
        val companionField = MyClassWithCompanion::class.java.getDeclaredField("Companion")

        println("=== companion の Companion static フィールド ===")
        println("フィールド名: ${companionField.name}")
        println("フィールド型: ${companionField.type.name}")
        println("フィールドの値 === MyClassWithCompanion.Companion: ${companionField.get(null) === MyClassWithCompanion.Companion}")

        assertSame(MyClassWithCompanion.Companion, companionField.get(null))
    }

    @Test
    fun `拡張関数はどのクラスのメソッドになるか`() {
        // ファイル名 ExtensionExample.kt → ExtensionExampleKt クラスになる
        val ktClass = Class.forName("study.ExtensionExampleKt")

        println("=== トップレベル・拡張関数の Java クラス ===")
        println("クラス名: ${ktClass.name}")

        val methods = ktClass.declaredMethods
        println("メソッド一覧:")
        methods.forEach { println("  ${it.toGenericString()}") }

        // 全メソッドが static
        assertTrue(methods.all { java.lang.reflect.Modifier.isStatic(it.modifiers) })
        println("→ 全メソッドが static: true")
    }

    @Test
    fun `@JvmStatic なし companion object のメソッドは static にならない`() {
        println("=== @JvmStatic なし companion のメソッド ===")
        val outerClass = MyClassWithCompanion::class.java

        // outer クラス自体に greet という static メソッドはない
        val staticMethods = outerClass.declaredMethods.filter {
            java.lang.reflect.Modifier.isStatic(it.modifiers)
        }
        println("MyClassWithCompanion の static メソッド: $staticMethods")

        // companion object 側のクラスにインスタンスメソッドとして定義される
        val companionClass = MyClassWithCompanion.Companion::class.java
        val companionMethods = companionClass.declaredMethods
        println("MyClassWithCompanion\$Companion のメソッド: ${companionMethods.map { it.name }}")

        assertTrue(companionMethods.any { it.name == "greet" })
    }

    @Test
    fun `@JvmStatic あり companion object のメソッドは outer クラスにも static で生成される`() {
        println("=== @JvmStatic あり companion のメソッド ===")
        val outerClass = MyClassWithJvmStatic::class.java

        val staticGreet = outerClass.declaredMethods.firstOrNull {
            it.name == "greet" && java.lang.reflect.Modifier.isStatic(it.modifiers)
        }
        println("MyClassWithJvmStatic の static greet: $staticGreet")

        assertTrue(staticGreet != null, "@JvmStatic を付けると outer クラスに static メソッドが生成される")
    }
}
