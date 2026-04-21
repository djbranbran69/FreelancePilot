enum LegalStatus { microEntrepreneur, ei, eurl, sasu }

enum ActivityCategory { bicServices, bncLiberal, bicVente }

extension LegalStatusX on LegalStatus {
  String get apiValue => switch (this) {
        LegalStatus.microEntrepreneur => 'MICRO_ENTREPRENEUR',
        LegalStatus.ei => 'EI',
        LegalStatus.eurl => 'EURL',
        LegalStatus.sasu => 'SASU',
      };

  String get label => switch (this) {
        LegalStatus.microEntrepreneur => 'Micro-entrepreneur',
        LegalStatus.ei => 'Entreprise individuelle',
        LegalStatus.eurl => 'EURL',
        LegalStatus.sasu => 'SASU',
      };

  static LegalStatus fromApi(String value) => LegalStatus.values.firstWhere(
        (e) => e.apiValue == value,
        orElse: () => LegalStatus.microEntrepreneur,
      );
}

extension ActivityCategoryX on ActivityCategory {
  String get apiValue => switch (this) {
        ActivityCategory.bicServices => 'BIC_SERVICES',
        ActivityCategory.bncLiberal => 'BNC_LIBERAL',
        ActivityCategory.bicVente => 'BIC_VENTE',
      };

  String get label => switch (this) {
        ActivityCategory.bicServices => 'Prestations BIC (commerciales)',
        ActivityCategory.bncLiberal => 'Prestations BNC (libérales)',
        ActivityCategory.bicVente => 'Vente de marchandises',
      };

  static ActivityCategory fromApi(String value) => ActivityCategory.values.firstWhere(
        (e) => e.apiValue == value,
        orElse: () => ActivityCategory.bicServices,
      );
}

class Profile {
  final String id;
  final String userId;
  final LegalStatus legalStatus;
  final ActivityCategory activityCategory;
  final double defaultDailyRate;
  final double chargesRate;
  final double incomeTaxRate;
  final bool vatLiable;
  final DateTime activityStartDate;
  final double microCeiling;

  const Profile({
    required this.id,
    required this.userId,
    required this.legalStatus,
    required this.activityCategory,
    required this.defaultDailyRate,
    required this.chargesRate,
    required this.incomeTaxRate,
    required this.vatLiable,
    required this.activityStartDate,
    required this.microCeiling,
  });

  factory Profile.fromJson(Map<String, dynamic> json) => Profile(
        id: json['id'] as String,
        userId: json['userId'] as String,
        legalStatus: LegalStatusX.fromApi(json['legalStatus'] as String),
        activityCategory: ActivityCategoryX.fromApi(json['activityCategory'] as String),
        defaultDailyRate: (json['defaultDailyRate'] as num).toDouble(),
        chargesRate: (json['chargesRate'] as num).toDouble(),
        incomeTaxRate: (json['incomeTaxRate'] as num?)?.toDouble() ?? 0,
        vatLiable: json['vatLiable'] as bool? ?? false,
        activityStartDate: DateTime.parse(json['activityStartDate'] as String),
        microCeiling: (json['microCeiling'] as num).toDouble(),
      );
}
