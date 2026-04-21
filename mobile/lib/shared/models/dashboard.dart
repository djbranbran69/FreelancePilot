class DashboardSnapshot {
  final DateTime periodStart;
  final DateTime periodEnd;
  final double cashedRevenue;
  final double forecastedRevenue;
  final double estimatedCharges;
  final double netAvailable;
  final double yearToDateRevenue;
  final double microCeiling;
  final double ceilingUsageRatio;

  const DashboardSnapshot({
    required this.periodStart,
    required this.periodEnd,
    required this.cashedRevenue,
    required this.forecastedRevenue,
    required this.estimatedCharges,
    required this.netAvailable,
    required this.yearToDateRevenue,
    required this.microCeiling,
    required this.ceilingUsageRatio,
  });

  factory DashboardSnapshot.fromJson(Map<String, dynamic> json) => DashboardSnapshot(
        periodStart: DateTime.parse(json['periodStart'] as String),
        periodEnd: DateTime.parse(json['periodEnd'] as String),
        cashedRevenue: (json['cashedRevenue'] as num).toDouble(),
        forecastedRevenue: (json['forecastedRevenue'] as num).toDouble(),
        estimatedCharges: (json['estimatedCharges'] as num).toDouble(),
        netAvailable: (json['netAvailable'] as num).toDouble(),
        yearToDateRevenue: (json['yearToDateRevenue'] as num).toDouble(),
        microCeiling: (json['microCeiling'] as num).toDouble(),
        ceilingUsageRatio: (json['ceilingUsageRatio'] as num).toDouble(),
      );
}
