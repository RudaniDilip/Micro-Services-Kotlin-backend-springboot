package com.dilip.microServices

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MicroServicesApplication

fun main(args: Array<String>) {
	runApplication<MicroServicesApplication>(*args)
}
