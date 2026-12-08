package aoc2026

import java.io.BufferedReader
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToLong

fun main() {
    val input = getInput()

    val passcode1 = solve(input)

    println("Passcode1: ${passcode1["SHOVEL"]}")
    println("Passcode1: ${passcode1["X"]}")

    println(passcode1.size)
}

private fun getInput(): List<String> {
    val bufferedReader: BufferedReader = File("aoc-2026-day-7-input.txt").bufferedReader()
    val inputString = bufferedReader.use { it.readText() }

    return inputString.split("\n")
}

private fun solve(input: List<String>): Map<String, Point2> {
    // 1. Collect all unique variable names
    val varNames = LinkedHashSet<String>()
    val parsed = input.map { line ->
        val parts = line.split(" ")
        val name = parts[0]
        varNames.add(name)

        when {
            line.contains("is at") -> {
                val (x, y) = parts.last().split(",")
                RiddleInstruction.Place(name, x.toDouble(), y.toDouble())
            }
            line.contains(" from ") -> {
                val (x, y) = parts[2].split(",")
                val from = parts.last()
                varNames.add(from)
                RiddleInstruction.Arith(name, x.toDouble(), y.toDouble(), from)
            }
            else -> {
                val a = parts[3]
                val b = parts[5]
                varNames.add(a)
                varNames.add(b)
                RiddleInstruction.Between(name, a, b)
            }
        }
    }

    val indexMap = varNames.withIndex().associate { it.value to it.index }
    val numVars = varNames.size
    val numEqs = parsed.size

    // Build augmented matrices [A | bx] and [A | by]
    val matX = Array(numEqs) { DoubleArray(numVars + 1) }
    val matY = Array(numEqs) { DoubleArray(numVars + 1) }

    parsed.forEachIndexed { row, inst ->
        when (inst) {
            is RiddleInstruction.Place -> {
                val col = indexMap.getValue(inst.name)
                matX[row][col] = 1.0
                matX[row][numVars] = inst.x

                matY[row][col] = 1.0
                matY[row][numVars] = inst.y
            }
            is RiddleInstruction.Arith -> {
                val colName = indexMap.getValue(inst.name)
                val colFrom = indexMap.getValue(inst.from)

                matX[row][colName] = 1.0
                matX[row][colFrom] = -1.0
                matX[row][numVars] = inst.x

                matY[row][colName] = 1.0
                matY[row][colFrom] = -1.0
                matY[row][numVars] = inst.y
            }
            is RiddleInstruction.Between -> {
                val colName = indexMap.getValue(inst.name)
                val colA = indexMap.getValue(inst.a)
                val colB = indexMap.getValue(inst.b)

                matX[row][colName] = 2.0
                matX[row][colA] = -1.0
                matX[row][colB] = -1.0
                matX[row][numVars] = 0.0

                matY[row][colName] = 2.0
                matY[row][colA] = -1.0
                matY[row][colB] = -1.0
                matY[row][numVars] = 0.0
            }
        }
    }

    val solvedX = gaussianElimination(matX, numVars)
    val solvedY = gaussianElimination(matY, numVars)

    val result = mutableMapOf<String, Point2>()
    for ((name, col) in indexMap) {
        val xVal = solvedX[col]
        val yVal = solvedY[col]
        if (xVal != null && yVal != null) {
            result[name] = Point2(xVal.roundToLong(), yVal.roundToLong())
        }
    }
    return result
}

private fun gaussianElimination(matrix: Array<DoubleArray>, numVars: Int): Map<Int, Double> {
    val numRows = matrix.size
    val eps = 1e-9
    var pivotRow = 0
    val pivotColForRow = IntArray(numRows) { -1 }

    // Forward elimination (Reduced Row Echelon Form)
    for (col in 0 until numVars) {
        if (pivotRow >= numRows) break

        // Partial pivoting: find row with largest absolute value in this column
        var maxRow = pivotRow
        for (r in pivotRow + 1 until numRows) {
            if (abs(matrix[r][col]) > abs(matrix[maxRow][col])) {
                maxRow = r
            }
        }

        if (abs(matrix[maxRow][col]) < eps) continue // Free variable / underdetermined column

        // Swap rows
        val temp = matrix[pivotRow]
        matrix[pivotRow] = matrix[maxRow]
        matrix[maxRow] = temp

        // Normalize pivot row
        val pivotVal = matrix[pivotRow][col]
        for (c in col..numVars) {
            matrix[pivotRow][c] /= pivotVal
        }

        // Eliminate column in all other rows (Gauss-Jordan)
        for (r in 0 until numRows) {
            if (r != pivotRow && abs(matrix[r][col]) > eps) {
                val factor = matrix[r][col]
                for (c in col..numVars) {
                    matrix[r][c] -= factor * matrix[pivotRow][c]
                }
            }
        }

        pivotColForRow[pivotRow] = col
        pivotRow++
    }

    // Extract uniquely determined variables (rows where only the pivot column is non-zero)
    val solutions = mutableMapOf<Int, Double>()
    for (r in 0 until pivotRow) {
        val pCol = pivotColForRow[r]
        if (pCol == -1) continue

        var hasOtherVars = false
        for (c in 0 until numVars) {
            if (c != pCol && abs(matrix[r][c]) > eps) {
                hasOtherVars = true
                break
            }
        }
        if (!hasOtherVars) {
            solutions[pCol] = matrix[r][numVars]
        }
    }
    return solutions
}

private data class Point2(val x: Long, val y: Long)

private sealed interface RiddleInstruction {
    data class Place(val name: String, val x: Double, val y: Double) : RiddleInstruction
    data class Arith(val name: String, val x: Double, val y: Double, val from: String) : RiddleInstruction
    data class Between(val name: String, val a: String, val b: String) : RiddleInstruction
}