package com.bbva.kpdr;

import com.bbva.elara.domain.transaction.Advice;
import com.bbva.elara.domain.transaction.Severity;
import com.bbva.kpdr.dto.cards.conditions.Condition;
import com.bbva.kpdr.lib.r003.KPDRR003;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Retrieves the data of the conditions associated with a client's card id
 *
 */
public class KPDRT00301ZZTransaction extends AbstractKPDRT00301ZZTransaction {

	private static final Logger LOGGER = LoggerFactory.getLogger(KPDRT00301ZZTransaction.class);

	/**
	 * The execute method...
	 */
	@Override
	public void execute() {
		LOGGER.info("KPDRT003 transaction execution starts");
		KPDRR003 kpdrR003 = this.getServiceLibrary(KPDRR003.class);

		
		List<Condition> out = kpdrR003.executeGetConditions(this.getCardid(), this.getCustomerid());
		
		this.setConditions(out);
		
		setSeverity(this.getAdvice());
		LOGGER.info("KPDRT003 transaction execution ends");
		
	}
	
	private void setSeverity(Advice advice) {
		if(advice != null) {
			setSeverity(Severity.ENR);
		}
	}

}
