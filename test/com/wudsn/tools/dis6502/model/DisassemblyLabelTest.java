/*
 * Copyright (C) 2026 <a href="https://www.wudsn.com" target="_top">Peter Dell</a>
 *
 * This file is part of dis6502.
 */
package com.wudsn.tools.dis6502.model;

/**
 * A user equate at a code address is defined once, by its line in the user
 * equates section, and only referenced in the code: defining it again as the
 * label of the instruction at its address made the listing fail to assemble
 * ("Label declared twice"). An address label without user equate is still
 * defined at its instruction.
 *
 * @author Peter Dell
 */
public final class DisassemblyLabelTest {

	private DisassemblyLabelTest() {
	}

	public static void testLabels() {
		Workspace workspace = DisassemblyTestUtility.createWorkspace();
		DisassemblyTestUtility.addCodeSegment(workspace, 0x2000, //
				0x20, 0x06, 0x20, // 2000 JSR $2006 (user equate MYSUB)
				0x20, 0x07, 0x20, // 2003 JSR $2007 (address label L2007)
				0x60, // 2006 RTS
				0x60); // 2007 RTS
		workspace.getUserEquateList().addEquate("MYSUB = $2006");

		Assert.stringEquals(DisassemblyTestUtility.getCodeListing(workspace),
				"org $2000 | jsr MYSUB | jsr L2007 | rts | L2007 rts");

		int myDefinitions = 0;
		for (String line : DisassemblyTestUtility.getLines(workspace)) {
			if (line.startsWith("MYSUB")) {
				myDefinitions++;
			}
		}
		Assert.longEquals(myDefinitions, 1); // Only "MYSUB equ $2006" in the user equates.
	}
}
