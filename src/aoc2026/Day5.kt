package aoc2026

import java.io.BufferedReader
import java.io.File

fun main() {
    val input = getInput()

    val instructions = input.map {
        if (it == "[oct]") {
            Instruction.Octale
        } else if (it == "[bksp]") {
            Instruction.Backspace
        } else if (it.startsWith("[/")) {
            Instruction.Divide(it.drop(2).dropLast(1).toInt())
        } else if (it.startsWith("[*")) {
            Instruction.Multiplication(it.drop(2).dropLast(1).toInt())
        } else if (it.contains("->")) {
            val a = it.split("->")
            Instruction.Transform(from = a.first().drop(1).toInt(), to = a.last().dropLast(1).toInt())
        } else {
            Instruction.Append(it.drop(1).dropLast(1).toInt())
        }
    }

    val passcode1 = solve1(instructions)
    val passcode2 = solve2(instructions)

    println("Passcode1: $passcode1")
    println("Passcode2: $passcode2")
}

private fun solve2(instructions: List<Instruction>): Int {
    recSolve2(input = "0", instructions = instructions)

    return resultsSolve2.sumOf { it.toInt() }
}

private val resultsSolve2 = mutableSetOf<String>()

private fun recSolve2(input: String, instructions: List<Instruction>) {
    instructions.forEach {
        val next = it.next(input)

        if (next.length < 5 && !resultsSolve2.contains(next)) {
            resultsSolve2.add(next)
            recSolve2(next, instructions)
        }
    }
}

private fun solve1(instructions: List<Instruction>): Int {
    recSolve1(input = "0", depth = 0, instructions = instructions)

    return resultsSolve1.sumOf { it.toInt() }
}

private val resultsSolve1 = mutableSetOf<String>()

private fun recSolve1(input: String, depth: Int, instructions: List<Instruction>) {
    if (depth == 3) return

    instructions.forEach {
        val next = it.next(input)

        resultsSolve1.add(next)
        recSolve1(next, depth + 1, instructions)
    }
}

sealed interface Instruction {
    fun next(input: String): String

    data class Multiplication(val factor: Int): Instruction {
        override fun next(input: String): String = (input.toInt() * factor).toString()
    }

    data class Transform(val from: Int, val to: Int): Instruction {
        override fun next(input: String): String {
            return buildString {
                input.forEach {
                    append(
                        if (it.digitToInt() == from) {
                            to.digitToChar()
                        } else {
                            it
                        }
                    )
                }
            }
        }
    }

    data class Append(val number: Int): Instruction {
        override fun next(input: String): String = if (input == "0") number.toString() else (input + number.toString())
    }

    data class Divide(val divisor: Int): Instruction {
        override fun next(input: String): String = (input.toInt() / divisor).toString()
    }

    data object Octale: Instruction {
        override fun next(input: String): String {
            return input.toInt().toString(8)
        }
    }

    data object Backspace: Instruction {
        override fun next(input: String): String {
            if (input.length == 1) return "0"

            return input.dropLast(1)
        }
    }
}

private fun getInput(): List<String> {
    val bufferedReader: BufferedReader = File("aoc-2026-day-5-input.txt").bufferedReader()
    val inputString = bufferedReader.use { it.readText() }

    return inputString.split(" ")
}