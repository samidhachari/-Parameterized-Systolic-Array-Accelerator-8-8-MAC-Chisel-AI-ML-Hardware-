# Automation script for Cocotb


# Makefile for Cocotb + Verilator Simulation

# --- Configuration ---
TOPLEVEL_LANG = verilog
# The top module name defined in Chisel
TOPLEVEL = SystolicArray 
# The generated Verilog file path (run 'sbt run' first)
VERILOG_SOURCES = $(PWD)/generated/SystolicArray.v
# The Python test file location
MODULE = src.test.python.test_systolic

# --- Simulator Settings ---
SIM ?= verilator
# Enable trace for waveform generation (crucial for debugging)
EXTRA_ARGS += --trace --trace-structs --trace-fst 

# Include cocotb standard simulation boilerplate
include $(shell cocotb-config --makefiles)/Makefile.sim
