import 'package:flutter_test/flutter_test.dart';
import 'package:intl/date_symbol_data_local.dart';
import 'package:freelancepilot/shared/utils/formatters.dart';

void main() {
  setUpAll(() async {
    await initializeDateFormatting('fr_FR');
  });

  test('formatCurrency prints french-locale euros', () {
    expect(formatCurrency(1234.5), contains('€'));
    expect(formatCurrency(0), isNotEmpty);
  });

  test('formatPercent prints french percent', () {
    expect(formatPercent(0.5), contains('%'));
  });
}
