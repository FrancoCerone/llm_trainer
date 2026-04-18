package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.CombinationListDto;
import com.cosmicdeflation.cryptogenerator.entity.Simulation;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.SimulationParamNotFoundException;
import com.cosmicdeflation.cryptogenerator.service.impl.util.CombinationsCalculator;
import com.cosmicdeflation.cryptogenerator.strategy.param.AbstractGenericParam;
import com.cosmicdeflation.cryptogenerator.strategy.param.StrategyParam;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AssignableTypeFilter;

import java.lang.reflect.Field;
import java.util.*;

@Log4j2
public class SimulationFactory {


    public static SimulationDto convertToDto(Simulation simulation) {
        return SimulationDto.builder()
                .id(simulation.getId())
                .name(simulation.getName())  // Assuming the Simulation class has a 'name' field
                .strategies(simulation.getTradingStrategies().stream()
                        .map(TradingStrategyFactory::create)
                        .toList())
                .build();
    }

    public static Simulation convertToEntity(SimulationDto simulationDto) {
        Simulation simulation = new Simulation();
        simulation.setId(simulationDto.getId());
        simulation.setName(simulationDto.getName());
        List<TradingStrategyDto> strategies = simulationDto.getStrategies();
        List<TradingStrategy> simulationStrategyList = strategies.stream().map(s -> convertDtoToEntity(s, simulation)).toList();
        simulation.setTradingStrategies(simulationStrategyList);
        return simulation;
    }

    private static TradingStrategy convertDtoToEntity(TradingStrategyDto strategyDto, Simulation simulation) {
        return TradingStrategyFactory.create(strategyDto);
    }

    // Metodo per generare le combinazioni di TradingStrategyDto
    public static Simulation generateSimulation(CreateSimulationRequest request) {
        CombinationsCalculator combinationsCalculator = new CombinationsCalculator();
        List<ParamArrayDto> paramArrayDtoList = createParamArray(request);
        List<CombinationListDto> lists = combinationsCalculator.calculateCombinations(paramArrayDtoList, request.getCombinationMode());
        log.info("Starting to create simulation with " + lists.size() + " strategies");
        List<TradingStrategy> tradingStrategy = lists.stream().map((e) -> createTradingStrategy(e, request, lists)).toList();
        return Simulation.builder()
                .name(request.getName())
                .tradingStrategies(tradingStrategy).build();
    }

    private static TradingStrategy createTradingStrategy(CombinationListDto e, CreateSimulationRequest request, List<CombinationListDto> lists) {
        int strategyIndex = lists.indexOf(e) + 1;
        String strategyName = request.getName();
        TradingStrategy strategy = TradingStrategy.builder()
                .name(strategyName)
                .type(TradingStrategy.Type.valueOf(request.getType().name()))
                .simulation(true)
                .preserveIterationData(request.isPreserveIterationData())
                .build();
        log.info("creating strategy: {} {}/{}", strategyName, strategyIndex, lists.size());
        for (CombinationElementDto combinationElementDto : e.getCombinationElements()) {
            String name = combinationElementDto.getName();
            String value = combinationElementDto.getValue();
            if (combinationElementDto.isGenericParam()) {
                // imposto gli attributi della strategia
                setFieldValue(strategy, name, value);
            } else {
                // imposto i parametri della strategia
                setParamValue(strategy, name, value, request.getType());
            }
        }

        return strategy;
    }


    public static List<ParamArrayDto> createParamArray(CreateSimulationRequest request) {
        List<ParamArrayDto> paramArrayDtoList = new ArrayList<>();
        try {
            Field[] fields = CreateSimulationRequest.class.getDeclaredFields();
            for (Field field : fields) {
                if (isStrategyFieldList(field)) {
                    field.setAccessible(true);
                    List<?> listValue = (List<?>) field.get(request);
                    List<String> stringList = convertListToStrings(listValue);
                    String[] stringArray = stringList.toArray(new String[0]);
                    if (listValue != null) {
                        ParamArrayDto paramArrayDto = ParamArrayDto.builder()
                                .name(field.getName())
                                .isGenericParam(true)
                                .elements(stringArray).build();
                        paramArrayDtoList.add(paramArrayDto);
                    }
                } else if (isStrategyParamList(field)) {
                    field.setAccessible(true);
                    List<SimulationParamDto> paramList = (List<SimulationParamDto>) field.get(request);

                    for (SimulationParamDto simulationParamDto : paramList) {
                        List<String> listValue = simulationParamDto.getValues();
                        List<String> stringList = convertListToStrings(listValue);
                        String[] stringArray = stringList.toArray(new String[0]);
                        ParamArrayDto paramArrayDto = ParamArrayDto.builder()
                                .name(simulationParamDto.getName())
                                .isGenericParam(false)
                                .elements(stringArray).build();
                        paramArrayDtoList.add(paramArrayDto);
                    }


                }
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Error accessing field value", e);
        }
        return paramArrayDtoList;

    }

    public static List<String> convertListToStrings(List<?> listValue) {
        List<String> stringList = new ArrayList<>();

        for (Object element : listValue) {
            // Usa il metodo toString() di ciascun elemento e aggiungi alla lista risultante
            stringList.add(getStringValueOrNull(element));
        }

        return stringList;
    }


    private static boolean isStrategyParamList(Field field) {
        return field.getName().equals("params");
    }

    private static boolean isStrategyFieldList(Field field) {
        return List.class.isAssignableFrom(field.getType()) && !field.getName().equals("params");
    }

    private static void setParamValue(TradingStrategy strategyDto, String name, String value, StrategyType type) {
        Class<? extends StrategyParam> implementationByType = findImplementationByType(type);
        List<AbstractGenericParam<?>> abstractGenericParams = extractParams(implementationByType);
        AbstractGenericParam<?> paramByName = findParamByName(abstractGenericParams, name);
        Object objectValue = Optional.ofNullable(value).map(o -> paramByName.convertValueFromString(value)).orElse(null);
        strategyDto.setParams(strategyDto.getParams() == null ? new HashMap<>() : strategyDto.getParams());
        strategyDto.getParams().put(name, objectValue);
    }


    public static <T> T extractInstance(AbstractGenericParam<?> abstractGenericParam, Class<T> targetType) {
        try {
            // Effettua il cast dell'AbstractGenericParam<?> al tipo desiderato
            return targetType.cast(abstractGenericParam);
        } catch (ClassCastException e) {
            // Gestisci l'eccezione se il cast non è possibile
            throw new RuntimeException("Impossibile effettuare il cast dell'istanza al tipo desiderato", e);
        }
    }

    public static AbstractGenericParam<?> findParamByName(List<AbstractGenericParam<?>> abstractGenericParams, String name) {
        for (AbstractGenericParam<?> param : abstractGenericParams) {
            if (param.getName().equals(name)) {
                return param;
            }
        }
        throw new SimulationParamNotFoundException(name);
    }

    public static List<AbstractGenericParam<?>> extractParams(Class<? extends StrategyParam> strategyParamClass) {
        List<AbstractGenericParam<?>> paramList = new ArrayList<>();
        try {
            // Otteniamo tutti i campi della classe
            Field[] fields = strategyParamClass.getDeclaredFields();
            // Scansioniamo i campi
            for (Field field : fields) {
                // Verifichiamo se il campo è di tipo AbstractGenericParam
                if (AbstractGenericParam.class.isAssignableFrom(field.getType())) {
                    // Impostiamo l'accesso al campo, in modo da poter leggere il valore
                    field.setAccessible(true);
                    // Otteniamo il valore del campo (istanza di AbstractGenericParam)
                    AbstractGenericParam<?> param = (AbstractGenericParam<?>) field.get(null);
                    // Aggiungiamo il parametro alla lista
                    paramList.add(param);
                }
            }
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        return paramList;
    }


    private static void setFieldValue(TradingStrategy tradingStrategyDto, String fieldName, Object objectValue) {
        try {
            Field field = TradingStrategy.class.getDeclaredField(fieldName.replace("List", ""));
            field.setAccessible(true);

            String stringValue = getStringValueOrNull(objectValue);
            if (field.getType() == Integer.class) {
                field.set(tradingStrategyDto, Integer.parseInt(stringValue));
            } else if (field.getType() == Decimal.class) {
                field.set(tradingStrategyDto, objectValue != null ? new Decimal(stringValue) : null); // Aggiungi la logica di conversione per Decimal
            } else if (field.getType() == String.class) {
                field.set(tradingStrategyDto, stringValue);
            } else if (field.getType() == Date.class) {
                field.set(tradingStrategyDto, parseDateString(stringValue));
            } else if (field.getType() == Boolean.class) {
                field.set(tradingStrategyDto, Boolean.parseBoolean(stringValue));
            } else if (field.getType().isEnum()) {
                if (fieldName.equals("intervalTypeList")) {
                    Enum<?> enumValue = Enum.valueOf(IntervalType.class, stringValue);
                    field.set(tradingStrategyDto, enumValue);
                }
                if (fieldName.equals("exchangeList")) {
                    Enum<?> enumValue = Enum.valueOf(Exchange.class, stringValue);
                    field.set(tradingStrategyDto, enumValue);
                }
                if (fieldName.equals("marketList")) {
                    Enum<?> enumValue = Enum.valueOf(Market.class, stringValue);
                    field.set(tradingStrategyDto, enumValue);
                }
            } else {
                // Aggiungi la logica di conversione per altri tipi
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new IllegalArgumentException(e);
        }
    }

    private static String getStringValueOrNull(Object value) {
        if (value instanceof Date) {
            return DateUtils.convertDateToString((Date) value);
        }
        return value != null ? value.toString() : null;
    }


    public static Date parseDateString(String dateString) {
        return DateUtils.convertStringToDate(dateString);
    }

    public static Set<Class<?>> getClassesImplementingInterface(Class<?> interfaceClass) {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AssignableTypeFilter(interfaceClass));

        // Specifica il package da scansionare
        Set<org.springframework.beans.factory.config.BeanDefinition> beanDefinitions = scanner.findCandidateComponents("com.cosmicdeflation.cryptogenerator.strategy.param");

        // Ottieni le classi corrispondenti
        return beanDefinitions.stream()
                .map(beanDefinition -> {
                    try {
                        return Class.forName(beanDefinition.getBeanClassName());
                    } catch (ClassNotFoundException e) {
                        throw new RuntimeException("Impossibile caricare la classe", e);
                    }
                })
                .collect(java.util.stream.Collectors.toSet());
    }


    public static Class<? extends StrategyParam> findImplementationByType(StrategyType strategyType) {
        Set<Class<?>> classes = getClassesImplementingInterface(StrategyParam.class);

        for (Class<?> clazz : classes) {
            try {
                StrategyParam instance = (StrategyParam) clazz.getDeclaredConstructor().newInstance();
                if (instance.getType() == strategyType) {
                    return (Class<? extends StrategyParam>) clazz;
                }
            } catch (Exception e) {
                // Gestire le eccezioni, ad esempio istanziare la classe
                // potrebbe fallire se non ha un costruttore senza argomenti
                e.printStackTrace();
            }
        }

        // Se non viene trovata alcuna corrispondenza, restituisci null o gestisci come desideri
        return null;
    }


}
