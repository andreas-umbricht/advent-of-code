package aoc2026

import java.io.BufferedReader
import java.io.File


fun main() {
    val input = getInput()

    quickSort(input.map { it.toInt() })

    val passcode1 = solve1()
    val passcode2 = solve2()

    println("Passcode1: $passcode1")
    println("Passcode2: $passcode2")
}

private fun solve1(): Int {
    return resultList.sortedByDescending { it.second }.take(3).fold(1) { a, b -> a * b.first }
}


private fun solve2(): Int {
    return resultList.sortedByDescending { it.second }.takeLast(3).fold(1) { a, b -> a * b.first }
}

val resultList = mutableListOf<Pair<Int, Int>>()

private fun quickSort(input: List<Int>): List<Int> {
    if (input.isEmpty()) {
        return listOf()
    } else if (input.size == 1) {
        resultList.add(input[0] to 1)

        return input
    }

    val pivot = input[0]
    val groups = input.groupBy {
        when {
            it < pivot -> -1
            it > pivot -> 1
            else -> 0
        }
    }

    resultList.add(pivot to groups[0].orEmpty().size)

    return quickSort(groups[-1].orEmpty()) + groups[0].orEmpty() + quickSort(groups[1].orEmpty())
}

private fun getInput(): List<String> {
    val bufferedReader: BufferedReader = File("aoc-2026-day-1-input.txt").bufferedReader()
    val inputString = bufferedReader.use { it.readText() }

    return inputString.split("\n")
}