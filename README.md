<div dir="rtl">

# مدیریت کارهای روزانه (To Do List)

برنامهٔ خط فرمان برای مدیریت فهرست‌ها و کارهای شخصی، نوشته‌شده با جاوا و ذخیره‌سازی درون‌حافظه‌ای.

**صدرا گلزاده — ۴۰۰۱۳۰۶۰** · میان‌ترم عملی فردی درس اصول طراحی نرم‌افزار، دانشگاه صنعتی امیرکبیر

گزارش کامل: [`docs/report/report.pdf`](docs/report/report.pdf)

## اجرا

تنها پیش‌نیاز، JDK نسخهٔ ۱۷ یا بالاتر است. در macOS و Linux:

</div>

```sh
scripts/run.sh
```

<div dir="rtl">

در همهٔ سیستم‌عامل‌ها، از پوشهٔ پروژه:

</div>

```sh
javac --release 17 -encoding UTF-8 -d out/main -sourcepath src/main/java src/main/java/ir/ac/aut/todo/bootstrap/TodoApplication.java
java -cp out/main ir.ac.aut.todo.bootstrap.TodoApplication
```

<div dir="rtl">

ورودی و خروجی برنامه UTF-8 است. در Windows پیش از اجرا `chcp 65001` را وارد کنید.

شمارهٔ هر گزینهٔ منو همان شمارهٔ داستان کاربری است. ابتدا با گزینهٔ ۱ ثبت‌نام کنید و سپس با گزینهٔ ۲ وارد شوید. اعداد را می‌توان با صفحه‌کلید فارسی هم وارد کرد. داده‌ها با پایان برنامه پاک می‌شوند.

## آزمون‌ها

</div>

```sh
scripts/fetch-tools.sh        # once: downloads JUnit and PlantUML into tools/
scripts/test.sh               # all tests
scripts/compare-behavior.sh   # plays every scenario on v1-initial and on HEAD
```

<div dir="rtl">

کار عقب‌افتاده فقط با گذشت روز پدید می‌آید. برای دیدن داستان ۱۲ بدون انتظار، سناریوی [`12-overdue-tasks.txt`](src/test/resources/scenarios/input/12-overdue-tasks.txt) تاریخ برنامه را جلو می‌برد و خروجی آن در [`expected/12-overdue-tasks.txt`](src/test/resources/scenarios/expected/12-overdue-tasks.txt) ثبت شده است.

## ساختار پروژه

</div>

```text
src/main/java/ir/ac/aut/todo/
  bootstrap/           starts the program and connects the layers
  cli/                 menu, input parsing and Persian texts
  cli/command/         one command per user story
  service/             use cases, login session and password hashing
  repository/          storage contracts
  repository/memory/   in-memory implementations
  model/               entities, value objects and error codes
src/test/java/         JUnit tests
src/test/resources/scenarios/
  input/               typed input for each user story
  expected/            transcripts recorded from the first version
docs/
  domain/              domain stories and domain model
  uml/                 UML diagrams
  architecture.md      responsibilities of each layer per user story
  report/              PDF report and its HTML source
scripts/               build, run, test and documentation scripts
```

<div dir="rtl">

فایل اصلی هر نمودار با پسوند `.puml` کنار تصویر آن است. پس از تغییر، `scripts/render-diagrams.sh` تصویرها و `scripts/build-report.sh` گزارش را دوباره می‌سازد.

## شاخه‌ها

هر مرحله شاخهٔ خود را دارد و با Pull Request در `develop` ادغام می‌شود؛ نسخهٔ نهایی به `main` می‌رود.

| شاخه | محتوا |
| --- | --- |
| `stage-1-domain-design` | داستان‌های دامنه و مدل دامنه |
| `stage-2-initial-implementation` | نسخهٔ اولیه، با برچسب `v1-initial` |
| `stage-3-layered-architecture` | بازطراحی لایه‌ای و مقایسهٔ رفتار |
| `stage-4-uml-diagrams` | نمودارهای UML |
| `stage-5-delivery` | راهنما و گزارش |

</div>
