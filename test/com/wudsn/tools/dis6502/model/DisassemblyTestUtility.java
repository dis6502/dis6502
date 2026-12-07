/*
 * Copyright (C) 2026 <a href="https://www.wudsn.com" target="_top">Peter Dell</a>
 *
 * This file is part of dis6502.
 */
package com.wudsn.tools.dis6502.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.wudsn.tools.dis6502.Application;
import com.wudsn.tools.dis6502.model.system.ComputerSystemFactory;
import com.wudsn.tools.dis6502.model.system.ComputerSystemType;

/**
 * Builds a workspace from a few bytes of program and disassembles it, for
 * the tests that check the listing text.
 *
 * @author Peter Dell
 */
public final class DisassemblyTestUtility {

	private DisassemblyTestUtility() {
	}

	/** An empty Atari 800 workspace. */
	public static Workspace createWorkspace() {
		Workspace workspace = new Workspace(new ComputerSystemFactory());
		workspace.setComputerSystemType(ComputerSystemType.ATARI800);
		return workspace;
	}

	/** Appends a binary segment with {@code data} at {@code address}; every byte's type is {@link MemoryType#UNKNOWN}. */
	public static Segment addSegment(Workspace workspace, int address, int... data) {
		SegmentList segmentList = workspace.getSegmentList();
		Segment segment = segmentList.insertSegmentAt(segmentList.getCount());
		segment.setHeader(FileHeader.ATARI_BINARY);
		segment.bBinary = true;
		segment.wBegin = address;
		segment.wEnd = address + data.length - 1;
		segment.createMemoryBlockFromBeginToEnd();
		for (int i = 0; i < data.length; i++) {
			segment.setData(i, data[i]);
		}
		return segment;
	}

	/** Like {@link #addSegment}, with every byte's type {@link MemoryType#CODE}. */
	public static Segment addCodeSegment(Workspace workspace, int address, int... code) {
		Segment segment = addSegment(workspace, address, code);
		segment.setType(0, MemoryType.CODE, code.length);
		return segment;
	}

	/** Runs all passes of the disassembly; the result is the workspace's {@link Workspace#getDisassemblyResult()}. */
	public static void disassemble(Workspace workspace) {
		Disassembly disassembly = new Disassembly();
		disassembly.setWorkspace(workspace);
		DisassemblyProgressMonitor monitor = new DisassemblyProgressMonitor(new Application());
		disassembly.setProgressMonitor(monitor);
		monitor.startDisassembly(disassembly);
	}

	/** {@link #disassemble}, then the text of all lines of the listing. */
	public static List<String> getLines(Workspace workspace) {
		disassemble(workspace);
		List<String> lines = new ArrayList<>();
		for (DisassemblyResult.LineIterator i = workspace.getDisassemblyResult().createLineIterator(); i.hasNext();) {
			lines.add(i.next().getLine());
		}
		return lines;
	}

	/** {@link #disassemble}, then the code lines, trimmed, without blank and comment lines. */
	public static List<String> getCodeLines(Workspace workspace) {
		disassemble(workspace);
		List<String> lines = new ArrayList<>();
		for (Iterator<DisassemblyLine> i = workspace.getDisassemblyResult().createLineIterator(DisassemblySectionType.CODE_LINES); i
				.hasNext();) {
			String line = i.next().getLine().trim();
			if (!line.isEmpty() && !line.startsWith(";")) {
				lines.add(line);
			}
		}
		return lines;
	}

	/** {@link #getCodeLines}, joined with " | ", runs of blanks collapsed - one string to compare a short listing with. */
	public static String getCodeListing(Workspace workspace) {
		return String.join(" | ", getCodeLines(workspace)).replaceAll("\\s+", " ");
	}
}
