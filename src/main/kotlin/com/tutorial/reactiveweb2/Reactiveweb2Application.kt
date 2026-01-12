package com.tutorial.reactiveweb2

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories

@SpringBootApplication
@ComponentScan(basePackages = [
	"com.tutorial.lesson",
	"com.tutorial.shared",
	"com.tutorial.reactiveweb2"  // Keep for Reactiveweb2Application and HelloController
])
@EnableR2dbcRepositories(basePackages = ["com.tutorial.lesson"])
class Reactiveweb2Application

fun main(args: Array<String>) {
	runApplication<Reactiveweb2Application>(*args)
}
