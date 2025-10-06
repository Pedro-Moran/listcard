package com.bbva.kpdr.lib.r003.impl;

import com.bbva.elara.configuration.manager.application.ApplicationConfigurationService;
import com.bbva.elara.library.AbstractLibrary;
import com.bbva.elara.utility.jdbc.JdbcUtils;
import com.bbva.kpdr.lib.r003.KPDRR003;
import com.bbva.kpdr.lib.rx03.KPDRRX03;

/**
 * This class automatically defines the libraries and utilities that it will use.
 */
public abstract class KPDRR003Abstract extends AbstractLibrary implements KPDRR003 {

	protected ApplicationConfigurationService applicationConfigurationService;

	protected JdbcUtils jdbcUtils;

	protected KPDRRX03 kpdrRX03;


	/**
	* @param applicationConfigurationService the this.applicationConfigurationService to set
	*/
	public void setApplicationConfigurationService(ApplicationConfigurationService applicationConfigurationService) {
		this.applicationConfigurationService = applicationConfigurationService;
	}

	/**
	* @param jdbcUtils the this.jdbcUtils to set
	*/
	public void setJdbcUtils(JdbcUtils jdbcUtils) {
		this.jdbcUtils = jdbcUtils;
	}

	/**
	* @param kpdrRX03 the this.kpdrRX03 to set
	*/
	public void setKpdrRX03(KPDRRX03 kpdrRX03) {
		this.kpdrRX03 = kpdrRX03;
	}

}