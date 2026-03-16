package study

import io.mockk.every
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * mockkStatic の使いどころを検証する。
 *
 * mockkStatic が使えるもの:
 *   - トップレベル関数・拡張関数 → コンパイル後は "ファイル名Kt" クラスの static メソッド
 *   - @JvmStatic 付き companion object のメソッド → outer クラスの static メソッドとして生成される
 *
 * 指定方法:
 *   mockkStatic("study.ExtensionExampleKt")       // クラス名（文字列）
 *   mockkStatic(String::shout)                    // 関数参照（Kotlin 拡張関数の場合）
 */
class MockkStaticTest {

    // --- トップレベル関数のモック ---

    @Test
    fun `トップレベル関数は mockkStatic でモックできる`() {
        mockkStatic("study.ExtensionExampleKt")
        try {
            every { topLevelGreet("World") } returns "Static Mocked!"

            val result = topLevelGreet("World")
            println("topLevelGreet 結果: $result")

            assertEquals("Static Mocked!", result)
            verify { topLevelGreet("World") }
        } finally {
            unmockkStatic("study.ExtensionExampleKt")
        }
    }

    // --- 拡張関数のモック ---

    @Test
    fun `String 拡張関数は mockkStatic でモックできる`() {
        mockkStatic("study.ExtensionExampleKt")
        try {
            every { "hello".shout() } returns "HIJACKED"

            val result = "hello".shout()
            println("shout 結果: $result (本来は HELLO!!!)")

            assertEquals("HIJACKED", result)
        } finally {
            unmockkStatic("study.ExtensionExampleKt")
        }
    }

    @Test
    fun `Int 拡張関数は mockkStatic でモックできる`() {
        mockkStatic("study.ExtensionExampleKt")
        try {
            every { 5.double() } returns 999

            val result = 5.double()
            println("double 結果: $result (本来は 10)")

            assertEquals(999, result)
        } finally {
            unmockkStatic("study.ExtensionExampleKt")
        }
    }

    @Test
    fun `関数参照でも mockkStatic できる`() {
        // 文字列ではなく KFunction 参照で指定するやり方
        mockkStatic(::topLevelGreet)
        try {
            every { topLevelGreet(any()) } returns "KFunction ref mocked!"

            val result = topLevelGreet("Kotlin")
            println("KFunction ref: $result")

            assertEquals("KFunction ref mocked!", result)
        } finally {
            unmockkStatic(::topLevelGreet)
        }
    }

    // --- @JvmStatic 付き companion のモック ---

    @Test
    fun `@JvmStatic付きcompanion でも Kotlin 呼び出しは companion 経由なので mockkObject が必要`() {
        // @JvmStatic を付けると Java から見て static メソッドが生成されるが、
        // Kotlin からの呼び出しは依然として Companion インスタンスのメソッドを経由する。
        // そのため Kotlin コードをモックするには mockkStatic ではなく mockkObject が必要。

        mockkObject(MyClassWithJvmStatic.Companion)
        try {
            every { MyClassWithJvmStatic.greet(any()) } returns "JvmStatic via mockkObject!"

            val result = MyClassWithJvmStatic.greet("Kotlin")
            println("@JvmStatic companion を mockkObject でモック: $result")

            assertEquals("JvmStatic via mockkObject!", result)
        } finally {
            unmockkObject(MyClassWithJvmStatic.Companion)
        }
    }

    @Test
    fun `@JvmStatic なし companion は mockkStatic でモックできない`() {
        // @JvmStatic がないと outer クラスに static メソッドが生成されないため
        // mockkStatic(MyClassWithCompanion::class) では greet をモックできない
        mockkStatic(MyClassWithCompanion::class)
        try {
            // every でモックを設定しようとすると「そんなメソッドはない」になる
            every { MyClassWithCompanion.greet("X") } returns "Should not work"
            val result = MyClassWithCompanion.greet("X")
            println("@JvmStatic なし companion を mockkStatic: $result")
            // モックが効いていない場合は本来の値が返る
        } catch (e: Exception) {
            println("期待通り: mockkStatic では @JvmStatic なし companion はモックできない: ${e.message}")
        } finally {
            unmockkStatic(MyClassWithCompanion::class)
        }
    }

    @Test
    fun `unmockkStatic 後は元の実装に戻る`() {
        mockkStatic("study.ExtensionExampleKt")
        every { topLevelGreet(any()) } returns "Mocked"
        unmockkStatic("study.ExtensionExampleKt")

        val result = topLevelGreet("World")
        println("unmockkStatic 後: $result")

        assertEquals("Hello, World! (from top-level function)", result)
    }
}
