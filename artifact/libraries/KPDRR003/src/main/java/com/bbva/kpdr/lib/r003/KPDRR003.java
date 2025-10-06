package com.bbva.kpdr.lib.r003;

import java.util.List;

import com.bbva.kpdr.dto.cards.conditions.Condition;

/**
 * The  interface KPDRR003 class...
 */
public interface KPDRR003 {

	/**
	 * The execute method...
	 */
	List<Condition> executeGetConditions(String cardId, String customerId);

}
