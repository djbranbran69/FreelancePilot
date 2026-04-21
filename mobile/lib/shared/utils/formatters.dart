import 'package:intl/intl.dart';

final _currencyFr = NumberFormat.currency(locale: 'fr_FR', symbol: '€', decimalDigits: 0);
final _currencyFr2 = NumberFormat.currency(locale: 'fr_FR', symbol: '€', decimalDigits: 2);
final _dateFr = DateFormat('d MMM y', 'fr_FR');
final _percent = NumberFormat.percentPattern('fr_FR');

String formatCurrency(num amount, {bool compact = false}) {
  return compact ? _currencyFr.format(amount) : _currencyFr2.format(amount);
}

String formatDate(DateTime date) => _dateFr.format(date);

String formatPercent(num ratio) => _percent.format(ratio);
