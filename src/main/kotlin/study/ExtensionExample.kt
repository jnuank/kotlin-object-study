package study

/**
 * トップレベル関数・拡張関数。
 *
 * Kotlin コンパイラはこれらを ExtensionExampleKt という名前の Java クラスの
 * static メソッドにコンパイルする（ファイル名 + "Kt" がデフォルト）。
 *
 * そのため mockkStatic("study.ExtensionExampleKt") でモックできる。
 * mockkObject は使えない（インスタンスが存在しないため）。
 *
 * @JvmName("ExtensionFunctions") などでクラス名を変えることも可能。
 */

/** トップレベル関数 */
fun topLevelGreet(name: String): String = "Hello, $name! (from top-level function)"

/** String の拡張関数 */
fun String.shout(): String = "${this.uppercase()}!!!"

/** Int の拡張関数 */
fun Int.double(): Int = this * 2
