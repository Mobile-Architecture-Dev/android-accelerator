package com.androidaccelerator.p09.ch07.graph

/** An arrow in the graph. `->` is implementation, and `=>` is api. */
data class Edge(val to: String, val api: Boolean)

class Graph(val modules: Map<String, List<Edge>>)

fun parse(text: String): Graph = Graph(
    text.lines().map { it.trim() }.filter { it.isNotEmpty() }.associate { line ->
        val api = "=>" in line
        val parts = line.split("->", "=>")
        parts[0].trim() to parts.getOrNull(1).orEmpty().split(",").map { it.trim() }.filter { it.isNotEmpty() }.map { Edge(it, api) }
    },
)
