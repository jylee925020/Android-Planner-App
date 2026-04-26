# 체크 플래너

오프라인 기반 Android 체크리스트 플래너입니다.

날짜별 할 일을 빠르게 기록하고, 오늘의 미완료 할 일을 앱 밖에서도 알림과 홈 화면 위젯으로 확인하는 것을 목표로 합니다.

## 주요 기능

- 오늘부터 7일간의 주간 계획 표시
- 월간 캘린더에서 날짜 선택
- 날짜별 할 일 추가, 수정, 삭제, 완료 체크
- 카테고리 생성, 수정, 삭제
- 카테고리별 색상 지정
- 앱 배경 테마와 위젯 배경 테마 설정
- 오늘의 미완료 할 일을 상단바 알림으로 표시
- 잠금화면 알림 표시 설정
- 알림 항상 표시 설정
- 홈 화면 위젯에서 오늘의 할 일 표시
- 자정 이후 알림과 위젯을 오늘 날짜 기준으로 자동 갱신
- 로컬 JSON 파일로 데이터 저장

## 화면 구성

- 메인 화면
  - 오늘부터 7일 날짜 표시
  - 날짜별 카테고리 색상 점 표시
  - 선택한 날짜의 체크리스트 표시
  - 우측 하단 `+` 버튼으로 할 일 추가

- 월간 캘린더
  - 상단 달력 아이콘으로 열기
  - 월 이동
  - 날짜별 카테고리 색상 점 표시
  - 날짜 선택 시 해당 날짜 체크리스트로 이동

- 설정 화면
  - 알림 설정
  - 앱/위젯 테마 설정
  - 카테고리 관리

## 데이터 저장

데이터는 앱 내부 저장소의 단일 JSON 파일에 저장됩니다.

```text
planner_data.json
```

데이터 구조는 날짜 중심입니다.

```text
PlannerData
 ├─ plans
 │   └─ DayPlan
 │       ├─ date
 │       └─ tasks
 ├─ categories
 └─ settings
```

현재는 클라우드 동기화나 외부 백업 기능은 포함하지 않습니다.

## 기술 스택

- Kotlin
- Jetpack Compose
- Material 3
- Android Notification
- Android App Widget
- Local JSON storage
- Gradle Kotlin DSL

## 요구 환경

- Android Studio
- Android SDK 36
- minSdk 26
- Java 11 호환 JDK

## 빌드

Windows PowerShell 기준:

```powershell
.\gradlew.bat :app:assembleDebug
```

Android Studio 내장 JDK를 직접 지정해야 하는 환경에서는:

```powershell
$env:JAVA_HOME='D:\Program Files\Android Studio\jbr'
.\gradlew.bat :app:assembleDebug
```

빌드 결과:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 홈 화면 위젯 추가 방법

Android 홈 화면에서 직접 추가합니다.

```text
홈 화면 빈 공간 길게 누르기 → 위젯 → PlannerApp → 오늘의 할 일
```

위젯을 누르면 앱이 열립니다.

## 알림 동작

- 알림에는 오늘의 미완료 할 일만 표시됩니다.
- 여러 항목은 쉼표로 이어서 표시됩니다.
- 완료된 항목은 알림에서 제외됩니다.
- 상단바 알림을 처음 켤 때 Android 13 이상에서는 알림 권한을 요청합니다.
- `항상 표시`가 켜져 있으면 알림을 지워도 가능한 경우 다시 생성합니다.

## 자정 갱신

앱은 다음 자정에 알림과 위젯을 오늘 날짜 기준으로 갱신하도록 예약합니다.

- 앱 실행 시 갱신 예약
- 자정 도달 시 알림/위젯 갱신
- 재부팅 후 갱신 예약 복구
- 날짜, 시간, 타임존 변경 시 갱신

Android 배터리 정책에 따라 실제 실행 시각은 기기 상태에 따라 조금 지연될 수 있습니다.

## 프로젝트 구조

```text
app/src/main/java/com/example/plannerapp
 ├─ data
 │   ├─ PlannerModels.kt
 │   └─ PlannerRepository.kt
 ├─ system
 │   ├─ DateChangeReceiver.kt
 │   ├─ NotificationDismissReceiver.kt
 │   ├─ PlannerAlarmScheduler.kt
 │   ├─ PlannerNotificationController.kt
 │   └─ PlannerWidgetProvider.kt
 ├─ ui
 │   ├─ MonthCalendarDialog.kt
 │   ├─ PlannerActions.kt
 │   ├─ PlannerApp.kt
 │   ├─ PlannerComponents.kt
 │   ├─ PlannerDialogs.kt
 │   ├─ PlannerFormatters.kt
 │   ├─ SettingsScreen.kt
 │   └─ WeekPlannerScreen.kt
 └─ MainActivity.kt
```

## 이후 개선 후보

- 데이터 백업/복원
- 할 일 순서 변경
- 빠른 연속 입력
- 위젯 디자인 개선
- ViewModel 기반 상태 관리 정리
- 테스트 코드 추가

