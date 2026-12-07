package aoc2026

import java.io.BufferedReader
import java.io.File

fun main() {
    val input = getInput()

    val passcode1 = solve1(input)
    val passcode2 = solve2(input)

    println("Passcode1: $passcode1")
    println("Passcode2: $passcode2")
}

private fun getInput(): List<String> {
    val bufferedReader: BufferedReader = File("aoc-2026-day-3-input.txt").bufferedReader()
    val inputString = bufferedReader.use { it.readText() }

    return inputString.split("\n")
}


private fun solve1(input: List<String>): Int {
    var result = 0

    input.forEachIndexed { rowIndex, row ->
        row.forEachIndexed { columnIndex, element ->
            if (element == '#') {
                var tmpX = columnIndex + 1
                var tmpY = rowIndex + 1

                while (tmpX <= input[0].lastIndex && tmpY <= input.lastIndex) {
                    if (input[tmpY][tmpX] == '#' && input[tmpY][columnIndex] == '#' && input[rowIndex][tmpX] == '#') {
                        result++
                    }

                    tmpX++
                    tmpY++
                }
            }
        }
    }

    return result
}

private fun solve2(input: List<String>): Int {
    var result = 0

    val grid = Array(input.size) { Array(input[0].length) { mutableListOf<Tree>() } }

    input.forEachIndexed { rowIndex, row ->
        row.forEachIndexed { columnIndex, element ->
            if (element == '#') {
                for (x in 0..<columnIndex) {
                    for (y in 0..rowIndex) {
                        if (input[y][x] == '#') {
                            grid[y][x].add(Tree(x = columnIndex, y = rowIndex))
                        }
                    }
                }
            }
        }
    }


    grid.forEachIndexed { rowIndex, row ->
        row.forEachIndexed { columnIndex, relevantPositions ->
            val t1X = columnIndex
            val t1Y = rowIndex

            relevantPositions.forEach {
                val t3X = t1X - (it.y - t1Y)
                val t3Y = t1Y + (it.x - t1X)

                if (t3X >= 0 && t3Y >= 0 && t3X <= input[0].lastIndex && t3Y <= input.lastIndex) {
                    if (input[t3Y][t3X] == '#') {
                        val t4X = t3X + (it.x - t1X)
                        val t4Y = t3Y + (it.y - t1Y)

                        if (t4X > 0 && t4Y > 0 && t4X <= input[0].lastIndex && t4Y <= input.lastIndex) {
                            if (input[t4Y][t4X] == '#') {
                                result++
                            }
                        }
                    }
                }
            }
        }
    }

    return result
}

private data class Tree(
    val x: Int,
    val y: Int,
)