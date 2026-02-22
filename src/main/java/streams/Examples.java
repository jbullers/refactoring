package streams;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

import static java.util.function.Predicate.not;
import static java.util.stream.Collectors.*;

public class Examples {

    /**
     * {@snippet :
     * if (attributeType == AttributeTypeEnum.EVENT_ZONES) {
     *     SedTrackThemeManager themeManager = eventList.getThemeManager();
     *     ISedGeotoolsFeatureManager featureManager = themeManager.getFeatureManagerOfType(ISedGeotoolsFeatureManager.class);
     *     List<String> supportedZoneTypes = featureManager.getSupportedZoneTypes();
     *
     *     List<String> zoneNames = new ArrayList<>();
     *     for (String zoneType : supportedZoneTypes) {
     *        List<CoveredZone> coveredZones = event.getCoveredZones(zoneType);
     *        if (coveredZones.isEmpty()) {
     *           continue;
     *        }
     *        zoneNames.add(coveredZones.stream().map(this::zoneName).collect(Collectors.joining(",")));
     *    }
     *    return zoneNames.stream().collect(Collectors.joining(";"));
     * }
     * }
     */
    static String zoneNames() {
        record CoveredZone(String name) {}
        record Event(Map<String, List<CoveredZone>> coveredZonesByType) {}

        var event = new Event(Map.of(
                "Type1", List.of(new CoveredZone("Zone1"), new CoveredZone("Zone2")),
                "Type2", List.of(),
                "Type3", List.of(new CoveredZone("Zone3"), new CoveredZone("Zone4"), new CoveredZone("Zone5")),
                "Type4", List.of(new CoveredZone("Zone6"), new CoveredZone("Zone7"))));

        var supportedZoneType = List.of("Type1", "Type2", "Type4");

        return supportedZoneType.stream()
                .map(type ->
                        event.coveredZonesByType().get(type).stream()
                                .map(CoveredZone::name)
                                .collect(joining(",")))
                .filter(not(String::isEmpty))
                .collect(joining(";"));
    }

    /**
     * {@snippet :
     *  public OptionalInt getSelectedSubtype() {
     *     if (getWeatherStringTypeManagers().size() != 1) return OptionalInt.empty();
     *
     *     Collection<WeatherStringTypeServiceUser> editingServiceUsers = getEditingServiceUsers();
     *
     *     long distinctSubtypes = editingServiceUsers.stream()
     *                                                .map(WeatherStringTypeServiceUser::getWeatherStringSubTypeForService)
     *                                                .distinct()
     *                                                .count();
     *     return distinctSubtypes == 1
     *            ? OptionalInt.of(getTheOneAndOnlyServiceUser().getWeatherStringSubTypeForService())
     *            : OptionalInt.empty();
     * }
     * }
     */
    static OptionalInt getSelectedSubtype() {
        record WeatherStringTypeServiceUser(int subtype) {}

        // heterogeneous
        var serviceUsers = List.of(
                new WeatherStringTypeServiceUser(1),
                new WeatherStringTypeServiceUser(2),
                new WeatherStringTypeServiceUser(1),
                new WeatherStringTypeServiceUser(3));

        // homogeneous
//        var serviceUsers = List.of(
//                new WeatherStringTypeServiceUser(1),
//                new WeatherStringTypeServiceUser(1),
//                new WeatherStringTypeServiceUser(1));

        return serviceUsers.stream()
                .map(WeatherStringTypeServiceUser::subtype)
                .collect(collectingAndThen(
                        toCollection(LinkedHashSet::new),
                        subtypes -> subtypes.size() == 1 ? OptionalInt.of(subtypes.getFirst()) : OptionalInt.empty()));
    }

    /**
     * {@snippet :
     * public List<String> getHurricaneNames(TimePoint systemTime) {
     *     Collection<String> nameList = new ArrayList<>();
     *     HurricaneNamesCfg hurricaneNamesCfg = getSedGeotoolsFeatureManagerCfgFromConfig().getHurricaneCfg();
     *     int year = systemTime.getYear();
     *
     *     if (hurricaneNamesCfg != null) {
     *        for (BasinListCfg basin : hurricaneNamesCfg.getBasinListCfg()) {
     *
     *            if (basin.hasAnnualListCfg()) {
     *                for (AnnualListCfg annualListCfg : basin.getAnnualListCfg()) {
     *                    if (annualListCfg.getYear() == year) {
     *                        nameList.addAll(Arrays.asList(annualListCfg.getAnnualNames()));
     *                    }
     *                }
     *            }
     *
     *            if (basin.hasSequencialListCfg()) {
     *                for (SequencialListCfg sequencialListCfg : basin.getSequencialListCfg()) {
     *                    nameList.addAll(Arrays.asList(sequencialListCfg.getSequenceNames()));
     *                }
     *            }
     *        }
     *     }
     *
     *     return nameList.stream().distinct().collect(Collectors.toList());
     * }
     * }
     */
    static List<String> getHurricaneNames() {
        record SequencialListCfg(String[] sequenceNames) {}
        record AnnualListCfg(int year, String[] annualNames) {}
        record BasinListCfg(String basin, AnnualListCfg annualListCfg, SequencialListCfg sequencialListCfg) {}
        record HurricaneNamesCfg(List<BasinListCfg> basinListCfg) {}

        int currentYear = 2026;

        var hurricaneNamesCfg = new HurricaneNamesCfg(
                List.of(new BasinListCfg(
                                "AL",
                                new AnnualListCfg(2026, new String[] { "Fred", "George", "Harry" }),
                                new SequencialListCfg(new String[] { "One", "Two", "Three" })),
                        new BasinListCfg(
                                "EP",
                                new AnnualListCfg(2026, new String[] { "Alice", "Betty", "Claire" }),
                                new SequencialListCfg(new String[] { "One", "Two", "Three" }))));

        return hurricaneNamesCfg.basinListCfg().stream()
                .<String>mapMulti((basinCfg, consumer) -> {
                    if (basinCfg.annualListCfg() instanceof AnnualListCfg(int year, var annualNames) && year == currentYear) {
                        for (var name : annualNames) {
                            consumer.accept(name);
                        }
                    }

                    if (basinCfg.sequencialListCfg() instanceof SequencialListCfg(var sequenceNames)) {
                        for (var name : sequenceNames) {
                            consumer.accept(name);
                        }
                    }
                })
                .distinct()
                .toList();
    }

    static void main() {
        IO.println(zoneNames());
        IO.println(getSelectedSubtype());
        IO.println(getHurricaneNames());
    }
}