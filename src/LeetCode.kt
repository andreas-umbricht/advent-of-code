import kotlin.collections.toIntArray

fun main() {
    /*twoSums(nums = listOf(-1,-2,-3,-4,-5).toIntArray(), target = -8).also { println(it.toList()) }
    twoSums(nums = listOf(3, 2, 4).toIntArray(), target = 6).also { println(it.toList()) }
    twoSums(nums = listOf(3, 3).toIntArray(), target = 6).also { println(it.toList()) }*/


    addTowNumbers(getInput(listOf(3, 4, 2)), getInput(listOf(4, 6, 5)))?.print()
    addTowNumbers(getInput(listOf(0)), getInput(listOf(0)))?.print()
    addTowNumbers(getInput(listOf(9, 9, 9, 9, 9, 9, 9)), getInput(listOf(9, 9, 9, 9)))?.print()
}

private fun ListNode.print() {
    var l: ListNode? = this

    val message = mutableListOf<Int>()

    while (l != null) {
        message.add(l.`val`)
        l = l.next
    }

    println(message.joinToString())
}

private fun getInput(l1: List<Int>): ListNode? {
    var latest: ListNode? = null

    l1.forEach {
        ListNode(it).apply { next = latest }.also { latest = it }
    }

    return latest
}

private fun addTowNumbers(l1: ListNode?, l2: ListNode?): ListNode? {
    var currentL1: ListNode? = l1
    var currentL2: ListNode? = l2

    var carry = 0

    val resList = mutableListOf<Int>()

    while (currentL1 != null || currentL2 != null) {
        val res = (currentL1?.`val` ?: 0) + (currentL2?.`val` ?: 0) + carry
        resList.add(0, res % 10)
        carry = if (res >= 10) 1 else 0

        currentL1 = currentL1?.next
        currentL2 = currentL2?.next
    }

    if (carry != 0) resList.add(0, carry)

    var latest: ListNode? = null

    resList.forEach {
        ListNode(it).apply { next = latest }.also { latest = it }
    }

    return latest
}

class ListNode(var `val`: Int) { var next: ListNode? = null }

private fun twoSums(nums: IntArray, target: Int): IntArray {
    val sorted = nums.withIndex().sortedBy { it.value }
    val numMap = buildMap {
        sorted.forEach { set(it.value, it.index) }
    }

    sorted.forEach {
        if (numMap[target - it.value] != null) {
            return listOf(it.index, numMap[target - it.value]!!).toIntArray()
        }
    }

    error("not found")
}