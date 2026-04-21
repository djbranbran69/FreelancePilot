class ChargesSimulation {
  final double revenueBase;
  final double urssafRate;
  final double urssafAmount;
  final double incomeTaxRate;
  final double incomeTaxAmount;
  final double cfeProvision;
  final double totalProvision;
  final double netAfterCharges;

  const ChargesSimulation({
    required this.revenueBase,
    required this.urssafRate,
    required this.urssafAmount,
    required this.incomeTaxRate,
    required this.incomeTaxAmount,
    required this.cfeProvision,
    required this.totalProvision,
    required this.netAfterCharges,
  });

  factory ChargesSimulation.fromJson(Map<String, dynamic> json) => ChargesSimulation(
        revenueBase: (json['revenueBase'] as num).toDouble(),
        urssafRate: (json['urssafRate'] as num).toDouble(),
        urssafAmount: (json['urssafAmount'] as num).toDouble(),
        incomeTaxRate: (json['incomeTaxRate'] as num).toDouble(),
        incomeTaxAmount: (json['incomeTaxAmount'] as num).toDouble(),
        cfeProvision: (json['cfeProvision'] as num).toDouble(),
        totalProvision: (json['totalProvision'] as num).toDouble(),
        netAfterCharges: (json['netAfterCharges'] as num).toDouble(),
      );
}
