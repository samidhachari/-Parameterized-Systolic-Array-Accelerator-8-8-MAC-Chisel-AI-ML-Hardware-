# Scala build definition


// This file configures the project dependencies and uses Scala Build Tool (sbt)

name := "systoligen_8x8"

version := "1.1"

scalaVersion := "2.13.10"

val chiselVersion = "3.6.0"

// Dependencies for Chisel and the test framework
libraryDependencies ++= Seq(
  "edu.berkeley.cs" %% "chisel3" % chiselVersion,
  "edu.berkeley.cs" %% "chiseltest" % "0.6.0" % "test"
)

// Enable Chisel compiler plugin
addCompilerPlugin("edu.berkeley.cs" % "chisel3-plugin" % chiselVersion cross CrossVersion.full)

// Set the main class for running the generator
mainClass := Some("systolic.SystolicGen")
