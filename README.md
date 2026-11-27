# Hannun In-App Review for Android

한눈 Android 앱이 Google Play의 인앱 리뷰 카드를 과도하지 않게 요청하도록 공통 정책과 생명주기 연결을 제공하는 AAR입니다.

## 관련 한눈 공통 모듈

- [Hannun AdMob for Android](https://github.com/softm/hannun-admob-android) — UMP 동의, 공통 광고 지면과 광고 생명주기
- [Hannun In-App Update for Android](https://github.com/softm/hannun-in-app-update-android) — Google Play 인앱 업데이트 정책과 생명주기
- [한눈·해요 공통 계정·보관소 웹 플랫폼](https://github.com/softm/softm.github.io/tree/main/services/suite-platform) — 공통 SNS 로그인과 사이트별 암호화 보관소

## 공통 정책

- Google Play 설치본의 Release 빌드에서만 동작
- 서로 12시간 이상 떨어진 실행을 5회 이상 경험
- 첫 사용 후 7일 이상 경과
- 포그라운드 진입 후 45초 동안 정상 사용한 시점에 요청
- 리뷰 요청 성공 후 120일, API 실패 후 14일 동안 재요청하지 않음
- 별도의 만족도 질문이나 별점 유도 팝업을 표시하지 않음
- Play가 리뷰 카드를 실제로 표시했거나 사용자가 리뷰를 제출했다고 간주하지 않음

Google Play 자체 할당량에 따라 호출에 성공해도 리뷰 카드가 표시되지 않을 수 있습니다.

## Requirements

- Android `compileSdk 36`, `minSdk 24`
- Java 17
- Google Play In-App Review `2.0.2`

## Install with JitPack

```kotlin
dependencies {
    implementation("com.github.softm:hannun-in-app-review-android:1.0.0")
}
```

## Activity integration

```java
private HannunInAppReviewManager appReviewer;

@Override protected void onCreate(Bundle state) {
    super.onCreate(state);
    appReviewer = new HannunInAppReviewManager(this);
}

@Override protected void onResume() {
    super.onResume();
    appReviewer.onResume();
}

@Override protected void onPause() {
    appReviewer.onPause();
    super.onPause();
}

@Override protected void onDestroy() {
    appReviewer.destroy();
    super.onDestroy();
}
```

## Verification

```bash
./gradlew test assembleRelease publishReleasePublicationToMavenLocal
```

실제 리뷰 카드 표시는 Play 내부 테스트 트랙 또는 내부 앱 공유로 설치한 앱에서 확인해야 합니다. `FakeReviewManager`는 API 성공만 합성하며 리뷰 UI를 표시하지 않습니다.

