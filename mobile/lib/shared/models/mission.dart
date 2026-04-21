enum MissionStatus { draft, inProgress, invoiced, paid, cancelled }

extension MissionStatusX on MissionStatus {
  String get apiValue => switch (this) {
        MissionStatus.draft => 'DRAFT',
        MissionStatus.inProgress => 'IN_PROGRESS',
        MissionStatus.invoiced => 'INVOICED',
        MissionStatus.paid => 'PAID',
        MissionStatus.cancelled => 'CANCELLED',
      };

  String get label => switch (this) {
        MissionStatus.draft => 'Prévisionnelle',
        MissionStatus.inProgress => 'En cours',
        MissionStatus.invoiced => 'Facturée',
        MissionStatus.paid => 'Encaissée',
        MissionStatus.cancelled => 'Annulée',
      };

  static MissionStatus fromApi(String value) => MissionStatus.values.firstWhere(
        (e) => e.apiValue == value,
        orElse: () => MissionStatus.draft,
      );
}

class Mission {
  final String id;
  final String clientName;
  final double dailyRate;
  final double plannedDays;
  final double completedDays;
  final DateTime? expectedPaymentDate;
  final MissionStatus status;
  final String? notes;
  final double forecastedRevenue;
  final double realizedRevenue;

  const Mission({
    required this.id,
    required this.clientName,
    required this.dailyRate,
    required this.plannedDays,
    required this.completedDays,
    required this.expectedPaymentDate,
    required this.status,
    required this.notes,
    required this.forecastedRevenue,
    required this.realizedRevenue,
  });

  factory Mission.fromJson(Map<String, dynamic> json) => Mission(
        id: json['id'] as String,
        clientName: json['clientName'] as String,
        dailyRate: (json['dailyRate'] as num).toDouble(),
        plannedDays: (json['plannedDays'] as num).toDouble(),
        completedDays: (json['completedDays'] as num).toDouble(),
        expectedPaymentDate: json['expectedPaymentDate'] == null
            ? null
            : DateTime.parse(json['expectedPaymentDate'] as String),
        status: MissionStatusX.fromApi(json['status'] as String),
        notes: json['notes'] as String?,
        forecastedRevenue: (json['forecastedRevenue'] as num).toDouble(),
        realizedRevenue: (json['realizedRevenue'] as num).toDouble(),
      );
}
