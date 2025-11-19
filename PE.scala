// The Processing Element (Cell)

package systolic

import chisel3._
import chisel3.util._

// A Decoupled Interface for the PE inputs
class PEIO(width: Int) extends Bundle {
  val in_a = Flipped(Decoupled(UInt(width.W))) // Input A (from left/system)
  val in_b = Flipped(Decoupled(UInt(width.W))) // Input B (from top/system)
  val out_a = Decoupled(UInt(width.W))          // Output A (to right)
  val out_b = Decoupled(UInt(width.W))          // Output B (to bottom)
  val out_sum = Output(UInt((width * 2).W))     // Final accumulator result
}

class PE(width: Int) extends Module {
  // We use the simpler Decoupled interface here, though the Array wrapper manages
  // the flow and only the data registers are strictly necessary for the systolic pipe.
  val io = IO(new PEIO(width))

  // Accumulator register (Wider to prevent overflow: 8*8 = 64 bits max, but 
  // 8 bits * 8 accumulation cycles = 512, requiring 9 bits total. We use 2*W for safety).
  val sum_reg = RegInit(0.U((width * 2).W))

  // Pipelining registers for input data (Critical for systolic array)
  // Registering prevents a long combinational path across the array.
  val a_data = RegNext(io.in_a.bits, 0.U)
  val b_data = RegNext(io.in_b.bits, 0.U)
  
  // MAC operation: C = C + (A * B)
  // Note: We ignore Valid/Ready flow inside the PE for simplicity, assuming data 
  // alignment is guaranteed by the array's staggered loading.
  sum_reg := sum_reg + (a_data * b_data)

  // Pass data to the neighbors (fully pipelined)
  io.out_a.bits := a_data
  io.out_b.bits := b_data

  // Simple flow control pass-through for output (ideal scenario)
  io.out_a.valid := io.in_a.valid
  io.out_a.ready := io.in_a.ready
  io.out_b.valid := io.in_b.valid
  io.out_b.ready := io.in_b.ready
  
  io.out_sum := sum_reg
}