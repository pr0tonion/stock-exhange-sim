package com.stocksim.exchange.simulator

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class SimulatorApplication

fun main(args: Array<String>) {
    println("Test")
    runApplication<SimulatorApplication>(*args)
}
