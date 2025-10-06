package com.bbva.kpdr.lib.r003.impl;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.bbva.kpdr.dto.cards.Amount;
import com.bbva.kpdr.dto.cards.conditions.AmountFormat;
import com.bbva.kpdr.dto.cards.conditions.ComposedCondition;
import com.bbva.kpdr.dto.cards.conditions.Condition;
import com.bbva.kpdr.dto.cards.conditions.DateFormat;
import com.bbva.kpdr.dto.cards.conditions.Format;
import com.bbva.kpdr.dto.cards.conditions.FormatCondition;
import com.bbva.kpdr.dto.cards.conditions.InfluencierVariable;
import com.bbva.kpdr.dto.cards.conditions.MaximumAmount;
import com.bbva.kpdr.dto.cards.conditions.MinimumAmount;
import com.bbva.kpdr.dto.cards.conditions.RateFormat;
import com.bbva.kpdr.dto.cards.conditions.TermFormat;
import com.bbva.kpdr.dto.cards.conditions.TextFormat;
import com.bbva.kpdr.lib.r003.impl.constants.CardConditionsConstants;

/**
 * The KPDRR003Impl class...
 */
public class KPDRR003Impl extends KPDRR003Abstract {

    private static final Logger LOGGER = LoggerFactory.getLogger(KPDRR003Impl.class);

    /**
     * The execute method...
     */
    @Override
    public List<Condition> executeGetConditions(String cardId, String customerId) {
        List<Condition> mapFullConditions = new ArrayList<Condition>();

        LOGGER.info("KPDRR003Impl - Parametros de entrada: {}", cardId);

        String globaltokenizedId = generateGlobalContract(cardId);

        mapFullConditions = kpdrRX03.executeGetConditionsComplete(globaltokenizedId, customerId);
        LOGGER.info("Returning kpdrRX03.executeGetConditionsComplete conditions list-> {}", mapFullConditions);

        if (CollectionUtils.isEmpty(mapFullConditions)) {
            List<Map<String, Object>> mapSelectConditionsOut = llamadaConditions(globaltokenizedId);
            if (!CollectionUtils.isEmpty(mapSelectConditionsOut)) {

                LOGGER.info("No data from Host");
                List<Map<String, Object>> mapSelectFormatsOut = llamadaFormats(globaltokenizedId);

                mapFullConditions = mapeoFullSalida(mapSelectConditionsOut, mapSelectFormatsOut);
                LOGGER.info("Returning conditions list-> {}", mapFullConditions);
            }
        }
        return mapFullConditions;
    }

    private List<Map<String, Object>> llamadaConditions(String cardId) {

        List<Map<String, Object>> queryForList = this.jdbcUtils
                .queryForList(CardConditionsConstants.QUERY_SELECT_CONDITIONS, cardId);
        LOGGER.info("Salida mapSelectConditionOut: {}", queryForList);

        return queryForList;

    }

    private List<Map<String, Object>> llamadaFormats(String cardId) {

        List<Map<String, Object>> queryForList = this.jdbcUtils
                .queryForList(CardConditionsConstants.QUERY_SELECT_FORMATS, cardId);
        LOGGER.info("Salida mapSelectFormatsOut: {}", queryForList);

        return queryForList;

    }

    private RateFormat rateFormatDetail(Map<String, Object> mapSelectFormatOut) {

        RateFormat rateFormat = new RateFormat();
        rateFormat.setFormatType(mapToString(mapSelectFormatOut.get(CardConditionsConstants.FORMAT_TYPE)));
        rateFormat.setRateUnit(mapToString(mapSelectFormatOut.get(CardConditionsConstants.RATEFORMAT_RATE_UNIT)));

        if (mapSelectFormatOut.get(CardConditionsConstants.RATEFORMAT_MIN_RATE) != null)
            rateFormat.setMinimumRate(mapToDouble(mapSelectFormatOut.get(CardConditionsConstants.RATEFORMAT_MIN_RATE)));
        if (mapSelectFormatOut.get(CardConditionsConstants.RATEFORMAT_RATE_VALUE) != null)
            rateFormat
                    .setMaximumRate(mapToDouble(mapSelectFormatOut.get(CardConditionsConstants.RATEFORMAT_RATE_VALUE)));

        return rateFormat;

    }

    private AmountFormat amountFormatDetail(Map<String, Object> mapSelectFormatOut) {

        AmountFormat amountFormat = new AmountFormat();
        Double formatAmount = mapToDouble(mapSelectFormatOut.get(CardConditionsConstants.AMOUNT_FORMAT_AMOUNT));
        if (formatAmount != null) {
            String formatCurrency = mapToString(mapSelectFormatOut.get(CardConditionsConstants.AMOUNT_FORMAT_CURRENCY));
            Amount amount = new Amount();
            amount.setAmount(formatAmount);
            amount.setCurrency(formatCurrency);
            amountFormat.setAmount(amount);
        }
        amountFormat.setFormatType(mapToString(mapSelectFormatOut.get(CardConditionsConstants.FORMAT_TYPE)));

        if (mapSelectFormatOut.get(CardConditionsConstants.AMOUNT_FORMAT_MIN_AMOUNT) != null) {
            MinimumAmount minimumAmount = new MinimumAmount();
            minimumAmount
                    .setAmount(mapToDouble(mapSelectFormatOut.get(CardConditionsConstants.AMOUNT_FORMAT_MIN_AMOUNT)));
            minimumAmount.setCurrency(
                    mapToString(mapSelectFormatOut.get(CardConditionsConstants.AMOUNT_FORMAT_MIN_CURRENCY)));
            amountFormat.setMinimumAmount(minimumAmount);
        }
        if (mapSelectFormatOut.get(CardConditionsConstants.AMOUNT_FORMAT_MAX_AMOUNT) != null) {
            MaximumAmount maximumAmount = new MaximumAmount();
            maximumAmount
                    .setAmount(mapToDouble(mapSelectFormatOut.get(CardConditionsConstants.AMOUNT_FORMAT_MAX_AMOUNT)));
            maximumAmount.setCurrency(
                    mapToString(mapSelectFormatOut.get(CardConditionsConstants.AMOUNT_FORMAT_MAX_CURRENCY)));
            amountFormat.setMaximumAmount(maximumAmount);
        }
        return amountFormat;

    }

    private TextFormat textFormatDetail(Map<String, Object> mapSelectFormatOut) {

        TextFormat textFormat = new TextFormat();
        textFormat.setFormatType((mapToString(mapSelectFormatOut.get(CardConditionsConstants.FORMAT_TYPE))));
        textFormat.setText(mapToString(mapSelectFormatOut.get(CardConditionsConstants.TEXT_FORMAT_TEXT)));
        textFormat.setDescription(mapToString(mapSelectFormatOut.get(CardConditionsConstants.TEXT_FORMAT_DESC)));

        return textFormat;

    }

    private TermFormat termFormatDetail(Map<String, Object> mapSelectFormatOut) {
        TermFormat termFormat = new TermFormat();

        termFormat.setFormatType((mapToString(mapSelectFormatOut.get(CardConditionsConstants.FORMAT_TYPE))));
        termFormat.setTermUnit(mapToString(mapSelectFormatOut.get(CardConditionsConstants.TERM_FORMAT_TERM_UNIT)));
        if (mapSelectFormatOut.get(CardConditionsConstants.TERM_FORMAT_TERM_VALUE) != null) {
            termFormat
                    .setTermValue(mapToDouble(mapSelectFormatOut.get(CardConditionsConstants.TERM_FORMAT_TERM_VALUE)));
        }
        if (mapSelectFormatOut.get(CardConditionsConstants.TERM_FORMAT_MIN_VALUE) != null) {
            termFormat.setTermValue(mapToDouble(mapSelectFormatOut.get(CardConditionsConstants.TERM_FORMAT_MIN_VALUE)));
        }
        if (mapSelectFormatOut.get(CardConditionsConstants.TERM_FORMAT_MAX_VALUE) != null) {
            termFormat.setTermValue(mapToDouble(mapSelectFormatOut.get(CardConditionsConstants.TERM_FORMAT_MAX_VALUE)));
        }

        return termFormat;

    }

    private Double mapToDouble(Object map) {
        BigDecimal bd = getBigDecimal(map);
        if (bd != null) {
            return bd.doubleValue();
        }
        return null;
    }

    private static BigDecimal getBigDecimal(Object value) {
        BigDecimal ret = null;
        if (value != null) {
            if (value instanceof BigDecimal) {
                ret = (BigDecimal) value;
            } else if (value instanceof String) {
                ret = new BigDecimal((String) value);
            } else if (value instanceof Number) {
                ret = BigDecimal.valueOf(((Number) value).doubleValue());
            } else {
                throw new ClassCastException("Not possible to coerce [" + value + "] from class " + value.getClass()
                        + " into a BigDecimal.");
            }
        }
        return ret;
    }

    private DateFormat dateFormatDetail(Map<String, Object> mapSelectFormatOut) {

        DateFormat dateFormat = new DateFormat();
        dateFormat.setFormatType((mapToString(mapSelectFormatOut.get(CardConditionsConstants.FORMAT_TYPE))));
        Timestamp timeStampDate = (Timestamp) mapSelectFormatOut.get(CardConditionsConstants.DATE_FORMAT_DATE);
        if (timeStampDate != null) {
            dateFormat.setDate(new Date(timeStampDate.getTime()));
        }
        Timestamp minimumDate = (Timestamp) mapSelectFormatOut.get(CardConditionsConstants.DATE_FORMAT_MIN_DATE);
        if (minimumDate != null) {
            dateFormat.setMinimumDate(new Date(minimumDate.getTime()));
        }

        Timestamp maximumDate = (Timestamp) mapSelectFormatOut.get(CardConditionsConstants.DATE_FORMAT_MAX_DATE);
        if (maximumDate != null) {
            dateFormat.setMaximumDate(new Date(maximumDate.getTime()));
        }

        return dateFormat;

    }

    private List<Condition> mapeoFullSalida(List<Map<String, Object>> mapSelectConditionsOut,
            List<Map<String, Object>> mapSelectFormatsOut) {
        List<Condition> conditions = new ArrayList<>();
        LOGGER.info("Salida mapSelectConditionOut, mapSelectFormatsOut : {} {}", mapSelectConditionsOut,
                mapSelectFormatsOut);
        for (Map<String, Object> mapSelectConditionOut : mapSelectConditionsOut) {

            Condition condition = new Condition();

            condition.setId(mapToString(mapSelectConditionOut.get(CardConditionsConstants.CONDITION_ID)));
            condition.setIsNegotiable(mapToBoolean(mapSelectConditionOut.get(CardConditionsConstants.IS_NEGOTIABLE)));
            condition.setDueDate(mapToDate(mapSelectConditionOut.get(CardConditionsConstants.DUE_DATE)));
            condition.setIsDefault(mapToBoolean(mapSelectConditionOut.get(CardConditionsConstants.IS_DEFAULT)));
            condition.setConditionType(mapToString(mapSelectConditionOut.get(CardConditionsConstants.CONDITION_TYPE)));
            condition.setFormats(
                    mapSelectFormatsOut.stream().map(formatOut -> mapFormatOutFromDB(condition.getId(), formatOut))
                            .filter(format -> format != null).collect(Collectors.toList()));

            ComposedCondition composedCondition = null;
            String composedConditionId = mapToString(
                    mapSelectConditionOut.get(CardConditionsConstants.COMPOSED_CONDITION_ID));
            if (composedConditionId != null) {
                composedCondition = new ComposedCondition();
                composedCondition.setId(composedConditionId);
                composedCondition.setName(obtainConsoleValue(CardConditionsConstants.CONSOLE_COMPOSED_CONDITION_NAME,
                        composedCondition.getId()));
                composedCondition.setDescription(obtainConsoleValue(
                        CardConditionsConstants.CONSOLE_COMPOSED_CONDITION_DESC, composedCondition.getId()));
                BigDecimal order = getBigDecimal(
                        mapSelectConditionOut.get(CardConditionsConstants.COMPOSED_CONDITION_ORDER));
                if (order != null) {
                    composedCondition.setOrder(order.intValue());

                }
                composedCondition.setInfluencierVariables(mapSelectFormatsOut.stream()
                        .map(formatOut -> mapInfluencerVariablesFromDB(composedConditionId, formatOut))
                        .filter(format -> format != null).collect(Collectors.toList()));

                condition.setComposedCondition(composedCondition);
                LOGGER.info("composedCondition: {}", composedCondition);
            }
            LOGGER.info("Salida condition: {}", condition);
            conditions.add(condition);

        }

        return conditions;

    }

    private InfluencierVariable mapInfluencerVariablesFromDB(String conditionId, Map<String, Object> formatOut) {
        InfluencierVariable iv = null;
        String ivId = mapToString(formatOut.get(CardConditionsConstants.INFLUENCER_VARIABLE_ID));
        if (ivId != null && conditionId.equalsIgnoreCase(ivId)) {
            iv = new InfluencierVariable();
            iv.setId(ivId);
            iv.setName(obtainConsoleValue(CardConditionsConstants.CONSOLE_INFLUENCER_VARIABLE_NAME, ivId));
            iv.setDescription(obtainConsoleValue(CardConditionsConstants.CONSOLE_INFLUENCER_VARIABLE_DESC, ivId));
            iv.setFormat(mapFormat(formatOut));

        }
        LOGGER.info("Salida InfluencerVariable: {}", iv);
        return iv;
    }

    private FormatCondition mapFormatOutFromDB(String conditionId, Map<String, Object> formatOut) {
        FormatCondition formatCondition = null;
        String conditionFormatId = mapToString(formatOut.get(CardConditionsConstants.CONDITION_ID));
        if (conditionId.equalsIgnoreCase(conditionFormatId)) {
            formatCondition = new FormatCondition();
            Format format = mapFormat(formatOut);
            formatCondition.setFormat(format);
            formatCondition.setIsDefault(mapToBoolean(formatOut.get(CardConditionsConstants.IS_DEFAULT)));
        }
        return formatCondition;
    }

    private Format mapFormat(Map<String, Object> formatOut) {
        String formatType = mapToString(formatOut.get(CardConditionsConstants.FORMAT_TYPE));
        Format format = new Format();

        if (formatType != null) {
            switch (formatType) {
                case CardConditionsConstants.RATEFORMAT:
                    format.setRateFormat(rateFormatDetail(formatOut));
                    break;

                case CardConditionsConstants.AMOUNTFORMAT:
                    format.setAmountFormat(amountFormatDetail(formatOut));
                    break;

                case CardConditionsConstants.TEXTFORMAT:
                    format.setTextFormat(textFormatDetail(formatOut));
                    break;

                case CardConditionsConstants.TERMFORMAT:
                    format.setTermFormat(termFormatDetail(formatOut));
                    break;

                case CardConditionsConstants.DATEFORMAT:
                    format.setDateFormat(dateFormatDetail(formatOut));
                    break;

                default:
                    LOGGER.info("No coincide con ninguna operación");
                    break;
            }
        }
        return format;
    }

    private String mapToString(Object map) {
        LOGGER.info("Linea mapToString: {}", map);
        String stringMap = null;
        if (map != null) {
            stringMap = map.toString();
        }
        return stringMap;
    }

    private Boolean mapToBoolean(Object map) {
        LOGGER.info("Linea mapToBoolean: {}", map);
        Boolean indicador = null;
        if (map != null) {
            indicador = Objects.requireNonNull(mapToString(map)).equalsIgnoreCase(CardConditionsConstants.YES);
        }
        return indicador;
    }

    private Date mapToDate(Object map) {
        LOGGER.info("Linea mapToDate: {}", map);
        Date date = null;
        if (map != null) {
            date = (Date) map;
        }
        return date;
    }

    private String obtainConsoleValue(String fieldKey, String valueKey) {
        return applicationConfigurationService.getProperty(fieldKey.concat(valueKey));

    }

    private String generateGlobalContract(String id) {
        String out = id;
        String flagPasarGlobal = this.applicationConfigurationService
                .getProperty(CardConditionsConstants.CHANGE_GLOBAL);

        LOGGER.info("**KPDRR003Impl - create - genera contrato global de tarjeta INI Id: {}, flag: {}", id,
                flagPasarGlobal);

        if (flagPasarGlobal == null || flagPasarGlobal.equalsIgnoreCase(CardConditionsConstants.NO)) {
            return out;
        }

        String countryCode = this.applicationConfigurationService.getProperty(CardConditionsConstants.COUNTRYCODE);
        String entityCode = this.applicationConfigurationService.getProperty(CardConditionsConstants.ENTITYCODE);

        if (!StringUtils.isEmpty(countryCode) && !StringUtils.isEmpty(entityCode)) {
            out = countryCode.concat(entityCode).concat(id);
        }
        LOGGER.info("**KPDRR003Impl - create - genera contrato global de tarjeta OUT: {}", out);

        return out;
    }

}
