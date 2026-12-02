package com.example.data

/**
 * Makes a free-text value safe for one CSV cell.
 *
 * - Line breaks become spaces so a note can never split a row.
 * - Values that start with = + - @ get a leading apostrophe so spreadsheet apps
 *   do not run them as formulas (CSV/formula injection).
 * - Values containing a comma or a double quote are wrapped in quotes, and inner
 *   quotes are doubled (RFC 4180).
 *
 * Use it for text columns only, not for plain numbers.
 */
internal fun csvField(value: String): String {
    var v = value.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ')
    if (v.isNotEmpty() && v[0] in charArrayOf('=', '+', '-', '@')) {
        v = "'$v"
    }
    return if (v.contains(',') || v.contains('"')) {
        "\"" + v.replace("\"", "\"\"") + "\""
    } else {
        v
    }
}
