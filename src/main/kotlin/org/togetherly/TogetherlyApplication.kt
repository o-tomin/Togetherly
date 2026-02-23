package org.togetherly

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class TogetherlyApplication

fun main(args: Array<String>) {
    runApplication<TogetherlyApplication>(*args)
}
