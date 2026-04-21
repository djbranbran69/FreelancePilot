import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/storage/secure_storage.dart';
import '../../../shared/models/user.dart';
import '../data/auth_repository.dart';

class AuthState {
  final bool loading;
  final bool initialized;
  final AppUser? user;
  final String? error;

  const AuthState({
    required this.loading,
    required this.initialized,
    required this.user,
    required this.error,
  });

  const AuthState.initial()
      : loading = false,
        initialized = false,
        user = null,
        error = null;

  bool get isAuthenticated => user != null;

  AuthState copyWith({bool? loading, bool? initialized, AppUser? user, String? error, bool clearUser = false, bool clearError = false}) {
    return AuthState(
      loading: loading ?? this.loading,
      initialized: initialized ?? this.initialized,
      user: clearUser ? null : (user ?? this.user),
      error: clearError ? null : (error ?? this.error),
    );
  }
}

class AuthController extends StateNotifier<AuthState> {
  final AuthRepository _repo;
  final SecureStorage _storage;

  AuthController(this._repo, this._storage) : super(const AuthState.initial()) {
    _bootstrap();
  }

  Future<void> _bootstrap() async {
    final token = await _storage.readToken();
    state = state.copyWith(
      initialized: true,
      user: token != null ? const AppUser(id: 'me', email: '') : null,
    );
  }

  Future<void> login(String email, String password) async {
    state = state.copyWith(loading: true, clearError: true);
    try {
      final result = await _repo.login(email: email, password: password);
      await _storage.saveToken(result.token);
      state = state.copyWith(loading: false, user: result.user, initialized: true);
    } catch (e) {
      state = state.copyWith(loading: false, error: _friendly(e));
    }
  }

  Future<void> register(String email, String password, String? fullName) async {
    state = state.copyWith(loading: true, clearError: true);
    try {
      final result = await _repo.register(email: email, password: password, fullName: fullName);
      await _storage.saveToken(result.token);
      state = state.copyWith(loading: false, user: result.user, initialized: true);
    } catch (e) {
      state = state.copyWith(loading: false, error: _friendly(e));
    }
  }

  Future<void> logout() async {
    await _storage.clear();
    state = const AuthState(loading: false, initialized: true, user: null, error: null);
  }

  String _friendly(Object error) {
    final msg = error.toString();
    if (msg.contains('401') || msg.contains('INVALID_CREDENTIALS')) {
      return 'Email ou mot de passe invalide.';
    }
    if (msg.contains('409') || msg.contains('EMAIL_ALREADY_USED')) {
      return 'Cet email est déjà utilisé.';
    }
    return 'Connexion impossible, réessayez.';
  }
}

final authControllerProvider = StateNotifierProvider<AuthController, AuthState>((ref) {
  return AuthController(ref.watch(authRepositoryProvider), ref.watch(secureStorageProvider));
});
