package aoc2026

import java.io.BufferedReader
import java.io.File
import kotlin.collections.forEach
import kotlin.math.sqrt

fun main() {
    val input = getInput()

    val passcode1 = solve1(input)
    val passcode2 = solve2(input)

    println("Passcode1: $passcode1")
    println("Passcode2: $passcode2")
}

private fun getInput(): List<String> {
    val bufferedReader: BufferedReader = File("aoc-2026-day-6-input.txt").bufferedReader()
    val inputString = bufferedReader.use { it.readText() }

    return inputString.split("\n")
}

private fun solve1(input: List<String>): Int {
    val lights = mutableMapOf<Int, Light>()
    fun getOrCreate(id: Int) = lights.getOrPut(id) { Light(id) }

    // 1. Parse undirected graph
    input.forEach { line ->
        val (left, right) = line.split("-")
        val a = getOrCreate(left.trim().toInt())
        for (targetStr in right.split(",")) {
            val b = getOrCreate(targetStr.trim().toInt())
            a.neighbors.add(b)
            b.neighbors.add(a)
        }
    }

    val n = sqrt(lights.size.toDouble()).toInt()
    require(n * n == lights.size) { "Total lights (${lights.size}) must form a square grid." }

    val grid = Array(n) { arrayOfNulls<Light>(n) }
    val placed = mutableSetOf<Light>()

    fun place(r: Int, c: Int, light: Light) {
        grid[r][c] = light
        placed.add(light)
    }

    // 2. Top-left corner (any node with degree 2)
    val topLeft = lights.values.first { it.neighbors.size == 2 }
    place(0, 0, topLeft)

    // 3. First row (nodes along the border have degree 3, ending at degree 2)
    for (c in 1 until n) {
        val prev = grid[0][c - 1]!!
        val expectedDegree = if (c == n - 1) 2 else 3
        val next = prev.neighbors.first { it !in placed && it.neighbors.size == expectedDegree }
        place(0, c, next)
    }

    // 4. Subsequent rows (uniquely determined by top and left neighbors)
    for (r in 1 until n) {
        val firstInRow = grid[r - 1][0]!!.neighbors.first { it !in placed }
        place(r, 0, firstInRow)

        for (c in 1 until n) {
            val above = grid[r - 1][c]!!
            val left = grid[r][c - 1]!!
            val next = above.neighbors.first { it !in placed && it in left.neighbors }
            place(r, c, next)
        }
    }

    // 5. Return the center light ID
    return grid[n / 2][n / 2]!!.id
}

class Light(val id: Int) {
    val neighbors = mutableSetOf<Light>()
}

private fun solve2(input: List<String>): Point {
    val lights = mutableMapOf<Int, Light>()
    fun getOrCreate(id: Int) = lights.getOrPut(id) { Light(id) }

    input.forEach { line ->
        val (left, right) = line.split("-")
        val a = getOrCreate(left.trim().toInt())
        for (targetStr in right.split(",")) {
            val b = getOrCreate(targetStr.trim().toInt())
            a.neighbors.add(b)
            b.neighbors.add(a)
        }
    }

    val n = sqrt(lights.size.toDouble()).toInt()
    require(n * n == lights.size) { "Total lights (${lights.size}) must form a square grid." }

    val grid = Array(n) { arrayOfNulls<Light>(n) }
    val placed = mutableSetOf<Light>()

    fun place(r: Int, c: Int, light: Light) {
        grid[r][c] = light
        placed.add(light)
    }

    val topLeft = lights.values.first { it.neighbors.size == 2 }
    place(0, 0, topLeft)

    for (c in 1 until n) {
        val prev = grid[0][c - 1]!!
        val expectedDegree = if (c == n - 1) 2 else 3
        val next = prev.neighbors.first { it !in placed && it.neighbors.size == expectedDegree }
        place(0, c, next)
    }

    for (r in 1 until n) {
        val firstInRow = grid[r - 1][0]!!.neighbors.first { it !in placed }
        place(r, 0, firstInRow)

        for (c in 1 until n) {
            val above = grid[r - 1][c]!!
            val left = grid[r][c - 1]!!
            val next = above.neighbors.first { it !in placed && it in left.neighbors }
            place(r, c, next)
        }
    }

    val puzzleGrid = Array(n) { r -> Array(n) { c -> grid[r][c]!! } }
    return findOrientedCoordinates(
        grid = puzzleGrid,
        anchors = mapOf(
            1 to Point(47, 30),
            2 to Point(29, 59),
            3 to Point(56, 35)
        ),
        targetId = 2026
    )
}

private fun findOrientedCoordinates(
    grid: Array<Array<Light>>,
    anchors: Map<Int, Point>,
    targetId: Int
): Point {
    val n = grid.size
    val localCoords = mutableMapOf<Int, Point>()
    for (r in 0 until n) {
        for (c in 0 until n) {
            localCoords[grid[r][c].id] = Point(r, c)
        }
    }

    // All 8 dihedral symmetries of an N x N grid
    val transforms: List<(Point) -> Point> = listOf(
        { p -> Point(p.x, p.y) },
        { p -> Point(p.x, n - 1 - p.y) },
        { p -> Point(n - 1 - p.x, p.y) },
        { p -> Point(n - 1 - p.x, n - 1 - p.y) },
        { p -> Point(p.y, p.x) },
        { p -> Point(p.y, n - 1 - p.x) },
        { p -> Point(n - 1 - p.y, p.x) },
        { p -> Point(n - 1 - p.y, n - 1 - p.x) }
    )

    val (firstId, firstTarget) = anchors.entries.first()
    val firstLocal = localCoords.getValue(firstId)

    for (transform in transforms) {
        val rotatedFirst = transform(firstLocal)
        val dx = firstTarget.x - rotatedFirst.x
        val dy = firstTarget.y - rotatedFirst.y

        val allMatch = anchors.all { (id, expected) ->
            val rot = transform(localCoords.getValue(id))
            rot.x + dx == expected.x && rot.y + dy == expected.y
        }

        if (allMatch) {
            val rotTarget = transform(localCoords.getValue(targetId))
            return Point(rotTarget.x + dx, rotTarget.y + dy)
        }
    }

    error("No valid grid orientation matched all anchor coordinates.")
}

private data class Point(val x: Int, val y: Int)