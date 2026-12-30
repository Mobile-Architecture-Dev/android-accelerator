package com.androidaccelerator.p16.loft.attic

/** Three old features. Nobody calls them any more, but nobody dared to delete them either. */
class FaxExporter { fun export(pages: Int) = List(pages) { "beep $it" }.joinToString() }
class ToolbarV1 { fun title(text: String) = text.uppercase() }
class SnowEffect { fun flakes(count: Int) = "*".repeat(count) }
