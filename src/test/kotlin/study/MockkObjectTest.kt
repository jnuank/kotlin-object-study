package study

import io.mockk.every
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * mockkObject の使いどころを検証する。
 *
 * mockkObject が使えるもの:
 *   - Kotlin の object 宣言 (MyObject)
 *   - companion object (MyClassWithCompanion.Companion)
 *
 * なぜこれらに mockkObject を使うのか:
 *   これらはバイトコード上でもインスタンス（シングルトン）として存在する。
 *   MockK は内部でそのインスタンス自体をモック化するため mockkObject を使う。
 */
class MockkObjectTest {

    // --- object 宣言のモック ---

    @Test
    fun `object 宣言は mockkObject でモックできる`() {
        mockkObject(MyObject)
        try {
            every { MyObject.greet("World") } returns "Mocked!"

            val result = MyObject.greet("World")
            println("object.greet 結果: $result")

            assertEquals("Mocked!", result)
            verify { MyObject.greet("World") }
        } finally {
            unmockkObject(MyObject)
        }
    }

    @Test
    fun `unmockkObject 後は元の実装に戻る`() {
        mockkObject(MyObject)
        every { MyObject.greet("World") } returns "Mocked!"
        unmockkObject(MyObject)

        val result = MyObject.greet("World")
        println("unmockkObject 後の結果: $result")

        assertEquals("Hello, World! (from object)", result)
    }

    // --- companion object のモック ---

    @Test
    fun `companion object は Companion インスタンスを mockkObject でモックする`() {
        // MyClassWithCompanion ではなく MyClassWithCompanion.Companion を渡す
        mockkObject(MyClassWithCompanion.Companion)
        try {
            every { MyClassWithCompanion.greet("Kotlin") } returns "Mocked companion!"

            val result = MyClassWithCompanion.greet("Kotlin")
            println("companion.greet 結果: $result")

            assertEquals("Mocked companion!", result)
        } finally {
            unmockkObject(MyClassWithCompanion.Companion)
        }
    }

    @Test
    fun `mockkObject に外側クラスを渡してもコンパニオンはモックされない`() {
        // MyClassWithCompanion は通常クラスなのでインスタンスではない
        // mockkObject に渡しても companion object 自体はモックされず、greet は本来の実装が呼ばれる
        // ※ MockK は例外を投げずに普通のクラスモックとして扱うが、静的呼び出しには効かない
        mockkObject(MyClassWithCompanion)
        try {
            // companion 経由の呼び出しはモックされない (MyClassWithCompanion.Companion が対象でないため)
            val result = MyClassWithCompanion.greet("Test")
            println("外側クラスを mockkObject: greet 結果 = $result (モックされていない)")
            // モックされていなければ本来の値が返る
            kotlin.test.assertEquals("Hello, Test! (from companion)", result)
        } finally {
            unmockkObject(MyClassWithCompanion)
        }
    }

    @Test
    fun `companion object の add も mockkObject でモックできる`() {
        mockkObject(MyClassWithCompanion.Companion)
        try {
            every { MyClassWithCompanion.add(any(), any()) } returns 999

            val result = MyClassWithCompanion.add(1, 2)
            println("companion.add(1, 2) 結果: $result (本来は 3)")

            assertEquals(999, result)
        } finally {
            unmockkObject(MyClassWithCompanion.Companion)
        }
    }
}
