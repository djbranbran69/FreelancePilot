class ApiException implements Exception {
  final int? statusCode;
  final String code;
  final String message;

  ApiException({required this.code, required this.message, this.statusCode});

  factory ApiException.fromDio(Object error) {
    if (error is ApiException) return error;
    if (error.toString().contains('DioException')) {
      return ApiException(code: 'NETWORK_ERROR', message: 'Erreur reseau, reessayez.');
    }
    return ApiException(code: 'UNKNOWN', message: error.toString());
  }

  @override
  String toString() => '[$code] $message';
}
