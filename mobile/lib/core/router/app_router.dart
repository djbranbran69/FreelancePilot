import 'package:flutter/foundation.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../features/alerts/presentation/alerts_screen.dart';
import '../../features/auth/application/auth_controller.dart';
import '../../features/auth/presentation/login_screen.dart';
import '../../features/auth/presentation/register_screen.dart';
import '../../features/charges/presentation/charges_screen.dart';
import '../../features/dashboard/presentation/dashboard_screen.dart';
import '../../features/missions/presentation/mission_edit_screen.dart';
import '../../features/missions/presentation/missions_screen.dart';
import '../../features/onboarding/presentation/onboarding_screen.dart';
import '../../features/shell/presentation/main_shell.dart';
import '../../features/splash/splash_screen.dart';

final appRouterProvider = Provider<GoRouter>((ref) {
  final listenable = _AuthListenable(ref);

  return GoRouter(
    initialLocation: '/splash',
    refreshListenable: listenable,
    redirect: (context, state) {
      final auth = ref.read(authControllerProvider);
      final loggingIn = state.matchedLocation == '/login' || state.matchedLocation == '/register';
      final onSplash = state.matchedLocation == '/splash';
      if (!auth.initialized) {
        return onSplash ? null : '/splash';
      }
      if (!auth.isAuthenticated) {
        return loggingIn ? null : '/login';
      }
      if (onSplash || loggingIn) {
        return '/dashboard';
      }
      return null;
    },
    routes: [
      GoRoute(path: '/splash', builder: (_, __) => const SplashScreen()),
      GoRoute(path: '/login', builder: (_, __) => const LoginScreen()),
      GoRoute(path: '/register', builder: (_, __) => const RegisterScreen()),
      GoRoute(path: '/onboarding', builder: (_, __) => const OnboardingScreen()),
      ShellRoute(
        builder: (context, state, child) => MainShell(child: child),
        routes: [
          GoRoute(path: '/dashboard', builder: (_, __) => const DashboardScreen()),
          GoRoute(
            path: '/missions',
            builder: (_, __) => const MissionsScreen(),
            routes: [
              GoRoute(path: 'new', builder: (_, __) => const MissionEditScreen()),
              GoRoute(
                path: ':id',
                builder: (_, s) => MissionEditScreen(missionId: s.pathParameters['id']),
              ),
            ],
          ),
          GoRoute(path: '/charges', builder: (_, __) => const ChargesScreen()),
          GoRoute(path: '/alerts', builder: (_, __) => const AlertsScreen()),
        ],
      ),
    ],
  );
});

class _AuthListenable extends ChangeNotifier {
  _AuthListenable(Ref ref) {
    ref.listen(authControllerProvider, (_, __) => notifyListeners());
  }
}
