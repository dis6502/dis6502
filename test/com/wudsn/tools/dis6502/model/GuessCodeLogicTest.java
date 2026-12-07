/*
 * Copyright (C) 2026 <a href="https://www.wudsn.com" target="_top">Peter Dell</a>
 *
 * This file is part of dis6502.
 */
package com.wudsn.tools.dis6502.model;

/**
 * Covers {@link GuessCodeLogic}'s "build a 16 bit pointer in two 8 bit
 * loads" idiom: the two loads are marked {@link MemoryType#LOBYTE}/{@link
 * MemoryType#HIBYTE} the same way as by the Low/High Byte dialog - the
 * marker on the opcode, the other half of the address in the operand's
 * type slot - and the program's bytes stay unchanged.
 *
 * @author Peter Dell
 */
public final class GuessCodeLogicTest {

	private GuessCodeLogicTest() {
	}

	public static void testPointerIdiom() {
		int[] program = { 0xA9, 0x80, // 2000 LDA #<$4180
				0x85, 0x80, // 2002 STA $80
				0xA9, 0x41, // 2004 LDA #>$4180
				0x85, 0x81, // 2006 STA $81
				0x60 }; // 2008 RTS
		Workspace workspace = DisassemblyTestUtility.createWorkspace();
		Segment segment = DisassemblyTestUtility.addSegment(workspace, 0x2000, program);

		new GuessCodeLogic(workspace).guess(segment, 0);

		for (int i = 0; i < program.length; i++) {
			Assert.longEquals(segment.getData(i), program[i]);
		}
		Assert.boolEquals(segment.getType(0) == MemoryType.LOBYTE, true);
		Assert.longEquals(segment.memoryBlock.getRawTypeAt(1), 0x41);
		Assert.boolEquals(segment.getType(4) == MemoryType.HIBYTE, true);
		Assert.longEquals(segment.memoryBlock.getRawTypeAt(5), 0x80);

		Assert.stringEquals(DisassemblyTestUtility.getCodeListing(workspace),
				"org $2000 | lda #<L4180 | sta L0080 | lda #>L4180 | sta L0081 | rts");
	}
}
