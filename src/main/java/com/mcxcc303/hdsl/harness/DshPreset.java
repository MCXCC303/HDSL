/*
 * HDSL
 * Copyright (C) 2026  HDSL contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.mcxcc303.hdsl.harness;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * One entry in the quick-install catalogue.
 *
 * @param id              a stable identifier
 * @param name            the i18n key of the display name shown in the wizard
 * @param spec            the package spec handed to `dsh plugin add`
 * @param description     the i18n key of a one-line explanation
 * @param recommended     whether the entry is preselected
 * @param requiresPnpm    whether installing needs `pnpm` on `PATH`
 * @param pinnedToHarness whether the installed version must equal the DeepSeek Harness version
 */
@NotNullByDefault
public record DshPreset(String id, String name, String spec, String description, boolean recommended,
                        boolean requiresPnpm, boolean pinnedToHarness) {

	// Creates a recommended preset that needs `pnpm`.
	public static DshPreset recommended(String id, String name, String spec, String description) {
		return new DshPreset(id, name, spec, description, true, true, false);
	}

	// Creates an optional preset that needs `pnpm`.
	public static DshPreset optional(String id, String name, String spec, String description) {
		return new DshPreset(id, name, spec, description, false, true, false);
	}

	// Creates an optional preset whose installed version must equal the DeepSeek Harness version.
	public static DshPreset optionalPinnedToHarness(String id, String name, String spec, String description) {
		return new DshPreset(id, name, spec, description, false, true, true);
	}
}
