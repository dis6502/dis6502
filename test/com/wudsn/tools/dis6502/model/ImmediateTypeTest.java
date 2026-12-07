/*
 * Copyright (C) 2026 <a href="https://www.wudsn.com" target="_top">Peter Dell</a>
 *
 * This file is part of dis6502.
 */
package com.wudsn.tools.dis6502.model;

/**
 * Covers {@link Disassembly#setImmediateType} and its counterpart {@link
 * Disassembly#isInstructionWithImmediate}.
 *
 * @author Peter Dell
 */
public final class ImmediateTypeTest {

	private ImmediateTypeTest() {
	}

	public static void testImmediateType() {
		Workspace workspace = DisassemblyTestUtility.createWorkspace();
		Segment segment = DisassemblyTestUtility.addCodeSegment(workspace, 0x2000, //
				0xA9, 0x41, // 2000 LDA #$41
				0x8D, 0x00, 0x30); // 2002 STA $3000

		// Not an immediate-mode instruction: nothing reported, nothing changed.
		Assert.boolEquals(getImmediateType(workspace, 2) == null, true);
		Assert.boolEquals(Disassembly.setImmediateType(workspace, 0, 2, MemoryType.STRING, 0), false);
		Assert.boolEquals(segment.getType(3) == MemoryType.CODE, true);

		Assert.boolEquals(getImmediateType(workspace, 0) == MemoryType.CODE, true);

		// Low byte: the marker goes on the opcode, the other half of the address into the operand's type slot.
		Assert.boolEquals(Disassembly.setImmediateType(workspace, 0, 0, MemoryType.LOBYTE, 0x30), true);
		Assert.boolEquals(segment.getType(0) == MemoryType.LOBYTE, true);
		Assert.longEquals(segment.memoryBlock.getType()[1] & 0xFF, 0x30);
		Assert.boolEquals(getImmediateType(workspace, 0) == MemoryType.LOBYTE, true);

		// High byte -> char constant: the marker must come off the opcode again.
		Assert.boolEquals(Disassembly.setImmediateType(workspace, 0, 0, MemoryType.HIBYTE, 0x12), true);
		Assert.boolEquals(getImmediateType(workspace, 0) == MemoryType.HIBYTE, true);
		Assert.boolEquals(Disassembly.setImmediateType(workspace, 0, 0, MemoryType.STRING, 0), true);
		Assert.boolEquals(segment.getType(0) == MemoryType.CODE, true);
		Assert.boolEquals(segment.getType(1) == MemoryType.STRING, true);
		Assert.boolEquals(getImmediateType(workspace, 0) == MemoryType.STRING, true);

		// Back to plain code, then unknown: both bytes.
		Assert.boolEquals(Disassembly.setImmediateType(workspace, 0, 0, MemoryType.CODE, 0), true);
		Assert.boolEquals(segment.getType(0) == MemoryType.CODE && segment.getType(1) == MemoryType.CODE, true);
		Assert.boolEquals(Disassembly.setImmediateType(workspace, 0, 0, MemoryType.UNKNOWN, 0), true);
		Assert.boolEquals(segment.getType(0) == MemoryType.UNKNOWN && segment.getType(1) == MemoryType.UNKNOWN, true);

		// A type no immediate operand can have.
		Assert.boolEquals(Disassembly.setImmediateType(workspace, 0, 0, MemoryType.WORD, 0), false);

		Assert.log("ImmediateTypeTest completed");
	}

	/**
	 * The other half of the address, stored in the operand's type slot, is
	 * any byte value - not only one below the number of {@link MemoryType}
	 * constants, which the disassembly had read as 0 before.
	 */
	public static void testImmediateTypeDisassembly() {
		Workspace workspace = DisassemblyTestUtility.createWorkspace();
		DisassemblyTestUtility.addCodeSegment(workspace, 0x2000, //
				0xA9, 0x41, // 2000 LDA #>$4180
				0xA2, 0x80, // 2002 LDX #<$4180
				0x60); // 2004 RTS
		Assert.boolEquals(Disassembly.setImmediateType(workspace, 0, 0, MemoryType.HIBYTE, 0x80), true);
		Assert.boolEquals(Disassembly.setImmediateType(workspace, 0, 2, MemoryType.LOBYTE, 0x41), true);

		Assert.stringEquals(DisassemblyTestUtility.getCodeListing(workspace),
				"org $2000 | lda #>L4180 | ldx #<L4180 | rts");
	}

	private static MemoryType getImmediateType(Workspace workspace, int offset) {
		MemoryType[] type = new MemoryType[1];
		return Disassembly.isInstructionWithImmediate(workspace, 0, offset, new int[1], type) ? type[0] : null;
	}
}
