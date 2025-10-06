package com.bbva.kpdr.lib.r003;

import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.aop.framework.Advised;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.bbva.elara.configuration.manager.application.ApplicationConfigurationService;
import com.bbva.elara.domain.transaction.Context;
import com.bbva.elara.domain.transaction.ThreadContext;
import com.bbva.elara.utility.jdbc.JdbcUtils;
import com.bbva.kpdr.dto.cards.conditions.Condition;
import com.bbva.kpdr.lib.r003.impl.KPDRR003Impl;
import com.bbva.kpdr.lib.r003.impl.constants.CardConditionsConstants;
import com.bbva.kpdr.lib.rx03.KPDRRX03;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:/META-INF/spring/KPDRR003-app.xml",
        "classpath:/META-INF/spring/KPDRR003-app-test.xml", "classpath:/META-INF/spring/KPDRR003-arc.xml",
        "classpath:/META-INF/spring/KPDRR003-arc-test.xml" })
public class KPDRR003Test {

    @Spy
    private Context context;

    @InjectMocks
    private KPDRR003Impl kpdrR003;
    @Mock
    private KPDRRX03 kpdrRx03;
    @Mock
    private JdbcUtils jdbcUtils;

    @Mock

    @Resource(name = "applicationConfigurationService")
    private ApplicationConfigurationService applicationConfigurationService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        context = new Context();
        ThreadContext.set(context);
        getObjectIntrospection();
    }

    private Object getObjectIntrospection() throws Exception {
        Object result = this.kpdrR003;
        if (this.kpdrR003 instanceof Advised) {
            Advised advised = (Advised) this.kpdrR003;
            result = advised.getTargetSource().getTarget();
        }
        return result;
    }

    @Test
    public void executeTest() {
        Mockito.when(jdbcUtils.queryForList(eq(CardConditionsConstants.QUERY_SELECT_CONDITIONS), anyString()))
                .thenReturn(mockConditionsResponse());
        Mockito.when(jdbcUtils.queryForList(eq(CardConditionsConstants.QUERY_SELECT_FORMATS), anyString()))
                .thenReturn(mockFormatsResponse());
        kpdrR003.executeGetConditions("123", "E234234");

        Assert.assertEquals(0, context.getAdviceList().size());

        Mockito.when(this.applicationConfigurationService.getProperty(CardConditionsConstants.CHANGE_GLOBAL))
                .thenReturn(null);
        kpdrR003.executeGetConditions("123", "E234234");
        Assert.assertEquals(0, context.getAdviceList().size());

        Mockito.when(this.applicationConfigurationService.getProperty(CardConditionsConstants.CHANGE_GLOBAL))
                .thenReturn("N");
        kpdrR003.executeGetConditions("123", "E234234");
        Assert.assertEquals(0, context.getAdviceList().size());

        Mockito.when(this.applicationConfigurationService.getProperty(CardConditionsConstants.CHANGE_GLOBAL))
                .thenReturn("Y");
        Mockito.when(this.applicationConfigurationService.getProperty(CardConditionsConstants.COUNTRYCODE))
                .thenReturn("PE");
        Mockito.when(this.applicationConfigurationService.getProperty(CardConditionsConstants.ENTITYCODE))
                .thenReturn("001");
        kpdrR003.executeGetConditions("123", "E234234");
        Assert.assertEquals(0, context.getAdviceList().size());

        Mockito.when(this.applicationConfigurationService.getProperty(CardConditionsConstants.CHANGE_GLOBAL))
                .thenReturn("Y");
        Mockito.when(this.applicationConfigurationService.getProperty(CardConditionsConstants.COUNTRYCODE))
                .thenReturn(null);
        Mockito.when(this.applicationConfigurationService.getProperty(CardConditionsConstants.ENTITYCODE))
                .thenReturn("001");
        kpdrR003.executeGetConditions("123", "E234234");
        Assert.assertEquals(0, context.getAdviceList().size());
    }

    @Test
    public void executeTestMultiCountry() {
        Mockito.when(jdbcUtils.queryForList(eq(CardConditionsConstants.QUERY_SELECT_CONDITIONS), anyString()))
                .thenReturn(new ArrayList<Map<String, Object>>());
        Mockito.when(jdbcUtils.queryForList(eq(CardConditionsConstants.QUERY_SELECT_FORMATS), anyString()))
                .thenReturn(new ArrayList<Map<String, Object>>());
        Mockito.when(kpdrRx03.executeGetConditionsComplete(anyString(), anyString()))
                .thenReturn(mockMultiCountryResponse());
        kpdrR003.executeGetConditions("123", "E234234");

        Assert.assertEquals(0, context.getAdviceList().size());
    }

    private List<Condition> mockMultiCountryResponse() {
        List<Condition> conditionList = new ArrayList<Condition>();
        Condition cond = new Condition();
        cond.setId("Id");
        cond.setName("CONDITION");
        conditionList.add(cond);
        return conditionList;
    }

    private List<Map<String, Object>> mockConditionsResponse() {

        List<Map<String, Object>> salidaBBDD = new ArrayList<>();

        Map<String, Object> conditionsMap = new HashMap<String, Object>();
        conditionsMap.put(CardConditionsConstants.CARD_ID, "123");
        conditionsMap.put(CardConditionsConstants.CONDITION_ID, "123455");
        conditionsMap.put(CardConditionsConstants.COMPOSED_CONDITION_ID, "123455");
        conditionsMap.put(CardConditionsConstants.CONSOLE_COMPOSED_CONDITION_NAME, "123455");
        conditionsMap.put(CardConditionsConstants.CONSOLE_COMPOSED_CONDITION_DESC, "123455");
        conditionsMap.put(CardConditionsConstants.COMPOSED_CONDITION_ORDER, new BigDecimal(3));

        conditionsMap.put(CardConditionsConstants.INFLUENCER_VARIABLE_ID, "123455");
        conditionsMap.put(CardConditionsConstants.CONSOLE_INFLUENCER_VARIABLE_NAME, "3");
        conditionsMap.put(CardConditionsConstants.CONSOLE_INFLUENCER_VARIABLE_DESC, "3");
        salidaBBDD.add(conditionsMap);

        /*
         * Map<String, Object> conditionsMap2 = new HashMap<String, Object>();
         * conditionsMap2.put(CardConditionsConstants.CARD_ID, "122");
         * conditionsMap2.put(CardConditionsConstants.CONDITION_ID, "123451");
         * conditionsMap2.put(CardConditionsConstants.INFLUENCER_VARIABLE_ID, "3");
         * conditionsMap2.put(CardConditionsConstants.CONSOLE_INFLUENCER_VARIABLE_NAME,
         * "3");
         * conditionsMap2.put(CardConditionsConstants.CONSOLE_INFLUENCER_VARIABLE_DESC,
         * "3");
         * salidaBBDD.add(conditionsMap2);
         */

        Map<String, Object> conditionsMap2 = new HashMap<String, Object>();
        conditionsMap2.put(CardConditionsConstants.CARD_ID, "122");
        conditionsMap2.put(CardConditionsConstants.CONDITION_ID, "123455");
        conditionsMap2.put(CardConditionsConstants.COMPOSED_CONDITION_ID, "123455");
        conditionsMap2.put(CardConditionsConstants.CONSOLE_COMPOSED_CONDITION_NAME, "123455");
        conditionsMap2.put(CardConditionsConstants.CONSOLE_COMPOSED_CONDITION_DESC, "123455");
        conditionsMap2.put(CardConditionsConstants.COMPOSED_CONDITION_ORDER, new BigDecimal(3));

        conditionsMap2.put(CardConditionsConstants.INFLUENCER_VARIABLE_ID, "3");
        conditionsMap2.put(CardConditionsConstants.CONSOLE_INFLUENCER_VARIABLE_NAME, "3");
        conditionsMap2.put(CardConditionsConstants.CONSOLE_INFLUENCER_VARIABLE_DESC, "3");
        salidaBBDD.add(conditionsMap2);

        Map<String, Object> conditionsMap3 = new HashMap<String, Object>();
        conditionsMap3.put(CardConditionsConstants.CARD_ID, "121");
        conditionsMap3.put(CardConditionsConstants.CONDITION_ID, "123455");
        conditionsMap3.put(CardConditionsConstants.COMPOSED_CONDITION_ID, "12234");
        conditionsMap3.put(CardConditionsConstants.CONSOLE_COMPOSED_CONDITION_NAME, "123455");
        conditionsMap3.put(CardConditionsConstants.CONSOLE_COMPOSED_CONDITION_DESC, "123455");
        conditionsMap3.put(CardConditionsConstants.COMPOSED_CONDITION_ORDER, new BigDecimal(3));

        conditionsMap3.put(CardConditionsConstants.INFLUENCER_VARIABLE_ID, null);
        conditionsMap3.put(CardConditionsConstants.CONSOLE_INFLUENCER_VARIABLE_NAME, "3");
        conditionsMap3.put(CardConditionsConstants.CONSOLE_INFLUENCER_VARIABLE_DESC, "3");
        salidaBBDD.add(conditionsMap3);

        return salidaBBDD;

    }

    private List<Map<String, Object>> mockFormatsResponse() {

        List<Map<String, Object>> salidaBBDD = new ArrayList<>();

        Map<String, Object> formatsMap1 = new HashMap<String, Object>();
        Map<String, Object> formatsMap2 = new HashMap<String, Object>();
        Map<String, Object> formatsMap3 = new HashMap<String, Object>();
        Map<String, Object> formatsMap4 = new HashMap<String, Object>();
        Map<String, Object> formatsMap5 = new HashMap<String, Object>();
        Map<String, Object> formatsMap6 = new HashMap<String, Object>();
        Map<String, Object> formatsMap7 = new HashMap<String, Object>();
        Map<String, Object> formatsMap8 = new HashMap<String, Object>();
        Map<String, Object> formatsMap9 = new HashMap<String, Object>();
        Map<String, Object> formatsMap10 = new HashMap<String, Object>();
        Map<String, Object> formatsMap11 = new HashMap<String, Object>();
        Map<String, Object> formatsMap12 = new HashMap<String, Object>();
        formatsMap1.put(CardConditionsConstants.CARD_ID, "123");
        formatsMap1.put(CardConditionsConstants.CONDITION_ID, "123455");
        formatsMap1.put(CardConditionsConstants.INFLUENCER_VARIABLE_ID, null);

        formatsMap2.put(CardConditionsConstants.FORMAT_TYPE, "TERM");
        formatsMap2.put(CardConditionsConstants.TERM_FORMAT_MIN_VALUE, "50");
        formatsMap2.put(CardConditionsConstants.CONDITION_ID, "123455");
        formatsMap2.put(CardConditionsConstants.TERM_FORMAT_TERM_VALUE, "3");
        formatsMap2.put(CardConditionsConstants.TERM_FORMAT_MAX_VALUE, "3");
        formatsMap2.put(CardConditionsConstants.TERM_FORMAT_MIN_VALUE, "3");
        formatsMap2.put(CardConditionsConstants.INFLUENCER_VARIABLE_ID, "123455");

        formatsMap3.put(CardConditionsConstants.FORMAT_TYPE, "TEXT");
        formatsMap3.put(CardConditionsConstants.TEXT_FORMAT_TEXT, "text");
        formatsMap3.put(CardConditionsConstants.CONDITION_ID, "123455");
        formatsMap3.put(CardConditionsConstants.INFLUENCER_VARIABLE_ID, "1");

        formatsMap4.put(CardConditionsConstants.FORMAT_TYPE, "AMOUNT");
        formatsMap4.put(CardConditionsConstants.AMOUNT_FORMAT_AMOUNT, new BigDecimal(100));
        formatsMap4.put(CardConditionsConstants.AMOUNT_FORMAT_CURRENCY, "EUR");
        formatsMap4.put(CardConditionsConstants.AMOUNT_FORMAT_MIN_AMOUNT, "0");
        formatsMap4.put(CardConditionsConstants.AMOUNT_FORMAT_MIN_CURRENCY, "EUR");
        formatsMap4.put(CardConditionsConstants.AMOUNT_FORMAT_MAX_AMOUNT, new Long(3000));
        formatsMap4.put(CardConditionsConstants.AMOUNT_FORMAT_MAX_CURRENCY, "EUR");
        formatsMap4.put(CardConditionsConstants.CONDITION_ID, "123455");

        formatsMap5.put(CardConditionsConstants.FORMAT_TYPE, "RATE");
        formatsMap5.put(CardConditionsConstants.RATEFORMAT_RATE_UNIT, "1");
        formatsMap5.put(CardConditionsConstants.RATEFORMAT_MAX_RATE, "1");
        formatsMap5.put(CardConditionsConstants.RATEFORMAT_RATE_VALUE, "1");
        formatsMap5.put(CardConditionsConstants.RATEFORMAT_MIN_RATE, "1");
        formatsMap5.put(CardConditionsConstants.CONDITION_ID, "123455");

        formatsMap6.put(CardConditionsConstants.CONDITION_ID, "123455");
        formatsMap6.put(CardConditionsConstants.FORMAT_TYPE, "DATE");
        formatsMap6.put(CardConditionsConstants.DATE_FORMAT_DATE, Timestamp.from(Instant.now()));
        formatsMap6.put(CardConditionsConstants.DATE_FORMAT_MIN_DATE, Timestamp.from(Instant.now()));
        formatsMap6.put(CardConditionsConstants.DATE_FORMAT_MAX_DATE, Timestamp.from(Instant.now()));

        formatsMap7.put(CardConditionsConstants.FORMAT_TYPE, "TERM");
        formatsMap7.put(CardConditionsConstants.TERM_FORMAT_MIN_VALUE, "50");
        formatsMap7.put(CardConditionsConstants.CONDITION_ID, "123455");

        formatsMap8.put(CardConditionsConstants.CONDITION_ID, "123455");
        formatsMap8.put(CardConditionsConstants.FORMAT_TYPE, "AMOUNT");

        formatsMap9.put(CardConditionsConstants.FORMAT_TYPE, "RATE");
        formatsMap9.put(CardConditionsConstants.RATEFORMAT_RATE_UNIT, "1");
        formatsMap9.put(CardConditionsConstants.RATEFORMAT_RATE_VALUE, "1");
        formatsMap9.put(CardConditionsConstants.CONDITION_ID, "123455");

        formatsMap10.put(CardConditionsConstants.CONDITION_ID, "123455");
        formatsMap10.put(CardConditionsConstants.FORMAT_TYPE, "DATE");

        formatsMap11.put(CardConditionsConstants.CONDITION_ID, "123455");
        formatsMap11.put(CardConditionsConstants.FORMAT_TYPE, "FORMAT");

        formatsMap12.put(CardConditionsConstants.CONDITION_ID, "123455");
        formatsMap12.put(CardConditionsConstants.FORMAT_TYPE, null);

        salidaBBDD.add(formatsMap1);
        salidaBBDD.add(formatsMap2);
        salidaBBDD.add(formatsMap3);
        salidaBBDD.add(formatsMap4);
        salidaBBDD.add(formatsMap5);
        salidaBBDD.add(formatsMap6);
        salidaBBDD.add(formatsMap7);
        salidaBBDD.add(formatsMap8);
        salidaBBDD.add(formatsMap9);
        salidaBBDD.add(formatsMap10);
        salidaBBDD.add(formatsMap11);
        salidaBBDD.add(formatsMap12);

        return salidaBBDD;

    }

}