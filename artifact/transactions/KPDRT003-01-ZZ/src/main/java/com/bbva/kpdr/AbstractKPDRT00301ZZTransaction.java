package com.bbva.kpdr;

import com.bbva.elara.transaction.AbstractTransaction;
import com.bbva.kpdr.dto.cards.conditions.Condition;
import java.util.List;

/**
 * In this class, the input and output data is defined automatically through the setters and getters.
 */
public abstract class AbstractKPDRT00301ZZTransaction extends AbstractTransaction {

	public AbstractKPDRT00301ZZTransaction(){
	}


	/**
	 * Return value for input parameter cardId
	 */
	protected String getCardid(){
		return (String)this.getParameter("cardId");
	}

	/**
	 * Return value for input parameter customerId
	 */
	protected String getCustomerid(){
		return (String)this.getParameter("customerId");
	}

	/**
	 * Set value for List<Condition> output parameter conditions
	 */
	protected void setConditions(final List<Condition> field){
		this.addParameter("conditions", field);
	}
}
