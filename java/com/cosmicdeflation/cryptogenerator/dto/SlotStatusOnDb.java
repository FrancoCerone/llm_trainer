package com.cosmicdeflation.cryptogenerator.dto;

public enum SlotStatusOnDb {
	// mean that the assets are already on DB
	TOTALLY_PRESENT,
	// mean that the assets aren't all on DB
	PARTIALLY_PRESENT,
	// not present
	ABSENT

}
