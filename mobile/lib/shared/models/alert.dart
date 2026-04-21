enum AlertSeverity { info, warning, critical }

extension AlertSeverityX on AlertSeverity {
  static AlertSeverity fromApi(String value) => switch (value) {
        'CRITICAL' => AlertSeverity.critical,
        'WARNING' => AlertSeverity.warning,
        _ => AlertSeverity.info,
      };
}

class AppAlert {
  final String code;
  final AlertSeverity severity;
  final String title;
  final String message;
  final DateTime? dueDate;
  final String? relatedMissionId;

  const AppAlert({
    required this.code,
    required this.severity,
    required this.title,
    required this.message,
    required this.dueDate,
    required this.relatedMissionId,
  });

  factory AppAlert.fromJson(Map<String, dynamic> json) => AppAlert(
        code: json['code'] as String,
        severity: AlertSeverityX.fromApi(json['severity'] as String),
        title: json['title'] as String,
        message: json['message'] as String,
        dueDate: json['dueDate'] == null ? null : DateTime.parse(json['dueDate'] as String),
        relatedMissionId: json['relatedMissionId'] as String?,
      );
}
