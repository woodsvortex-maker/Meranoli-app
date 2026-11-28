package com.meranoli.beta;
/** Fresh onboarding screen is a one-time local event, not an authentication guarantee. */
final class IntroRoute {
  static boolean shouldShow(boolean seen,boolean legacyDone,boolean alreadySignedIn){return !seen&&!legacyDone&&!alreadySignedIn;}
}
