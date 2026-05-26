# User Auth

## Purpose
Authentication system using Supabase email/password with anonymous fallback. Provides session persistence, auth state-driven repository decoration, and standard login/register/logout screens.

## ADDED Requirements

### Requirement: Supabase Email/Password Auth
The system SHALL authenticate users via Supabase email/password using the supabase-kt GoTrue client. Auth tokens SHALL be stored in platform secure storage (EncryptedSharedPreferences on Android, Keychain on iOS).

#### Scenario: Successful login
- **WHEN** user submits valid email and password credentials
- **THEN** supabase-kt auth.signInWith() is called, the token is persisted to secure storage, and AuthState transitions to SIGNED_IN

#### Scenario: Failed login
- **WHEN** user submits invalid credentials
- **THEN** AuthState transitions to ERROR with the appropriate error message displayed

### Requirement: Anonymous Fallback
The system SHALL allow anonymous usage via a "Skip" / "Continue without account" button. Anonymous sessions SHALL be persisted until app reinstall.

#### Scenario: Using app anonymously
- **WHEN** user taps "Continue without account"
- **THEN** supabase-kt auth.signInAnonymously() creates an anonymous session, no sync features are available, and data is local-only

### Requirement: Session Persistence
The system SHALL restore the auth session on app launch by checking platform secure storage for a stored token. If found, AuthState SHALL transition to SIGNED_IN; if not, to SIGNED_OUT.

#### Scenario: Session restored on relaunch
- **WHEN** app launches and a valid token exists in secure storage
- **THEN** the session is restored, AuthState transitions to SIGNED_IN, and the user bypasses the login screen

### Requirement: Auth State as StateFlow
The system SHALL expose auth state as a StateFlow of sealed class AuthState (SIGNED_OUT, SIGNING_IN, SIGNED_IN, ERROR). All auth-dependent UI and repositories SHALL observe this flow.

#### Scenario: Auth state change triggers UI update
- **WHEN** AuthState transitions from SIGNING_IN to SIGNED_IN
- **THEN** the login screen dismisses and the main app content is displayed

### Requirement: Repository Decoration
The system SHALL wrap DAOs with SyncAwareRepository when signed in (creating SyncOperations on mutations) and use DriftOnlyRepository when signed out (direct DAO access only).

#### Scenario: Repository switches on sign in
- **WHEN** user signs in from anonymous mode
- **THEN** RepositoryFactory switches from DriftOnlyRepository to SyncAwareRepository, and subsequent data mutations queue sync operations

#### Scenario: Repository switches on sign out
- **WHEN** user signs out
- **THEN** RepositoryFactory switches to DriftOnlyRepository, and sync operations are no longer created

### Requirement: Login Screen
The system SHALL provide a login screen with email and password fields, validation (non-empty, email format), a submit button, a "Skip" link for anonymous, and forgot password link.

#### Scenario: Login form validation
- **WHEN** user submits an empty email field
- **THEN** a validation error "Email is required" is displayed

### Requirement: Register Screen
The system SHALL provide a register screen with email, password, and confirm password fields. Validation SHALL require matching passwords and minimum 6 characters. On success, the user SHALL be auto-signed-in.

#### Scenario: Password mismatch
- **WHEN** user enters password "abc123" and confirm password "abc124"
- **THEN** a validation error "Passwords do not match" is displayed

### Requirement: Logout
The system SHALL clear the session, reset repositories to DriftOnly mode, and navigate to the login screen on sign out.

#### Scenario: User signs out
- **WHEN** user taps Sign Out and confirms in the dialog
- **THEN** supabase-kt auth.signOut() is called, the stored token is cleared, AuthState transitions to SIGNED_OUT, and the AuthScreen is presented

## State
```kotlin
sealed class AuthState {
    data object SignedOut : AuthState()
    data object SigningIn : AuthState()
    data class SignedIn(val user: UserInfo) : AuthState()
    data class Error(val message: String) : AuthState()
}

data class UserInfo(
    val id: String,
    val email: String?,
    val isAnonymous: Boolean,
    val createdAt: Long
)

data class AuthCredentials(
    val email: String,
    val password: String
)
```

## UI
```
AuthScreen (shown when AuthState is SIGNED_OUT)
├── AppLogo (breakdex wordmark, centered)
├── LoginForm
│   ├── EmailField (text input, keyboard type email)
│   ├── PasswordField (text input, password obscured, toggle visibility)
│   ├── LoginButton (primary, full width)
│   ├── ForgotPasswordLink ("Forgot?")
│   └── RegisterLink ("Create account")
├── RegisterForm
│   ├── EmailField
│   ├── PasswordField
│   ├── ConfirmPasswordField
│   ├── RegisterButton (primary, full width)
│   └── BackToLoginLink
└── SkipAuthButton ("Continue without account")

LogoutAction (in Settings)
├── UserInfoRow (email, member since)
├── SignOutButton (destructive style)
└── ConfirmSignOutDialog
```

## Data Flow
1. App launch → AuthService.restoreSession() checks platform secure storage for stored token
2. Token found → supabase-kt session restore → AuthState transitions to SIGNED_IN → RepositoryFactory creates SyncAwareRepository
3. No token → AuthState transitions to SIGNED_OUT → RepositoryFactory creates DriftOnlyRepository
4. Login form submit → AuthService.signIn(email, password) → supabase-kt auth.signInWith() → on success, store token, emit SIGNED_IN
5. Register form submit → AuthService.signUp(email, password) → supabase-kt auth.signUp() → on success, auto-sign-in
6. Skip button → AuthService.signInAnonymously() → supabase-kt auth.signInAnonymously() → anonymous session created
7. Sign out → AuthService.signOut() → supabase-kt auth.signOut() → clear stored token → AuthState transitions to SIGNED_OUT → repository switches
8. Decorator pattern: SyncAwareRepository intercepts each DAO mutation, calls super, then inserts SyncOperation into sync_operations table
