// The 8x8 Mesh Generator

package systolic

import chisel3._
import chisel3.util._

// Parameters for the 8x8 design
object ArrayConfig {
  val N = 8 // Array Size (N x N)
  val W = 8 // Data Width (e.g., 8-bit integers)
}

// Top-level Module: Manages the clock, reset, and I/O interface
class SystolicArray(rows: Int, cols: Int, width: Int) extends Module {
  val io = IO(new Bundle {
    // Decoupled Inputs for Matrix A (Input from Left)
    val in_a = Flipped(Decoupled(Vec(rows, UInt(width.W)))) 
    // Decoupled Inputs for Matrix B (Input from Top)
    val in_b = Flipped(Decoupled(Vec(cols, UInt(width.W)))) 
    
    // Output Matrix C (Accumulated Sums)
    val out_sum = Output(Vec(rows, Vec(cols, UInt((width * 2).W)))) 
  })

  // Instantiate the Grid of PEs
  val mesh = Seq.fill(rows, cols)(Module(new PE(width)))

  // Connect the Clock and Reset to all PEs (Chisel automatically handles global signals)
  // The system reset is implicitly connected.

  // The Generator Loop: Wiring the 8x8 Mesh
  for (r <- 0 until rows) {
    for (c <- 0 until cols) {
      
      // 1. Horizontal Connections (A - Rows)
      if (c == 0) {
        // Left Edge: Connect to System Input A
        io.in_a.ready := mesh(r)(c).io.in_a.ready // Top-level ready is driven by the first column
        mesh(r)(c).io.in_a.valid := io.in_a.valid
        mesh(r)(c).io.in_a.bits := io.in_a.bits(r)
      } else {
        // Internal: Connect to Left Neighbor (Pipelined connection)
        mesh(r)(c).io.in_a <> mesh(r)(c - 1).io.out_a
      }

      // 2. Vertical Connections (B - Columns)
      if (r == 0) {
        // Top Edge: Connect to System Input B
        io.in_b.ready := mesh(r)(c).io.in_b.ready // Top-level ready is driven by the first row
        mesh(r)(c).io.in_b.valid := io.in_b.valid
        mesh(r)(c).io.in_b.bits := io.in_b.bits(c)
      } else {
        // Internal: Connect to Top Neighbor (Pipelined connection)
        mesh(r)(c).io.in_b <> mesh(r - 1)(c).io.out_b
      }

      // 3. Map Outputs
      io.out_sum(r)(c) := mesh(r)(c).io.out_sum
    }
  }
}

// Main object to run the generator and output Verilog
object SystolicGen extends App {
  // Generate the 8x8 Array with 8-bit inputs
  emitVerilog(new SystolicArray(ArrayConfig.N, ArrayConfig.N, ArrayConfig.W), Array("--target-dir", "generated"))
}