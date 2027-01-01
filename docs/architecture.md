<div dir="rtl">

# معماری لایه‌ای

هر لایه فقط از لایه‌های نوشته‌شده در ستون دوم استفاده می‌کند. آزمون `LayerRulesTest` این قاعده را در هر اجرا بررسی می‌کند.

| لایه | اجازهٔ استفاده از | مسئولیت |
| --- | --- | --- |
| `cli` | `service`، `model` | پرسیدن ورودی، تبدیل متن به مقدار، نمایش نتیجه و متن خطاها |
| `service` | `repository`، `model` | اجرای هر داستان کاربری، بررسی ورود و مالکیت، اعمال قواعد |
| `repository` | `model` | قرارداد ذخیره و جست‌وجوی داده‌ها |
| `repository.memory` | `repository`، `model` | پیاده‌سازی درون‌حافظه‌ای قراردادها |
| `model` | هیچ‌کدام | موجودیت‌ها، اشیای مقداری و قواعد خود آن‌ها |
| `bootstrap` | همه | انتخاب پیاده‌سازی‌ها، اتصال لایه‌ها و راه‌اندازی |

## مسئولیت لایه‌ها در هر داستان کاربری

| داستان | `cli` | سرویس | مخزن |
| --- | --- | --- | --- |
| ۱. ثبت‌نام | `RegisterCommand`: پرسیدن نام و رمز، نمایش نتیجه | `AccountService.register`: اعتبارسنجی، یکتایی نام، هش رمز | `UserRepository`: `findByUsername`، `nextId`، `save` |
| ۲. ورود | `LoginCommand`: پرسیدن نام و رمز، خوشامد | `AccountService.login`: بررسی رمز، آغاز نشست | `UserRepository`: `findByUsername` |
| ۳. خروج | `LogoutCommand`: اعلام خروج | `AccountService.logout`: پایان نشست | — |
| ۴. ایجاد فهرست | `CreateListCommand`: پرسیدن نام، نمایش شناسه | `TaskListService.createList`: طول و یکتایی نام برای کاربر | `TaskListRepository`: `findByOwner`، `nextId`، `save` |
| ۵. مشاهدهٔ فهرست‌ها | `ShowListsCommand`: نمایش سطرها یا پیام نبود فهرست | `TaskListService.summaries`: شمارش کارهای انجام‌نشده | `TaskListRepository`: `findByOwner`؛ `TaskRepository`: `findByListId` |
| ۶. حذف فهرست | `DeleteListCommand`: پرسیدن شناسه، نمایش نتیجه | `TaskListService.deleteList`: مالکیت و خالی بودن | `TaskListRepository`: `findByIdAndOwner`، `deleteById`؛ `TaskRepository`: `findByListId` |
| ۷. افزودن کار | `AddTaskCommand`: پرسیدن مقادیر، تبدیل اولویت و تاریخ | `TaskService.addTask`: مالکیت فهرست، عنوان، مهلت | `TaskListRepository`: `findByIdAndOwner`؛ `TaskRepository`: `nextId`، `save` |
| ۸. مشاهدهٔ کارها | `ShowTasksCommand`: نمایش کارها، «بدون مهلت» یا پیام خالی بودن | `TaskService.tasksOf`: مالکیت فهرست | `TaskListRepository`: `findByIdAndOwner`؛ `TaskRepository`: `findByListId` |
| ۹. ویرایش کار | `EditTaskCommand`: نمایش کار، ساختن `TaskChanges` | `TaskService.editTask`: مالکیت، وضعیت، اعتبار همهٔ مقادیر پیش از ذخیره | `TaskRepository`: `findById`، `save`؛ `TaskListRepository`: `findByIdAndOwner` |
| ۱۰. تغییر وضعیت | `ChangeStatusCommand`: نمایش وضعیت فعلی، پرسیدن وضعیت جدید | `TaskService.changeStatus`: مالکیت، رد وضعیت تکراری | `TaskRepository`: `findById`، `save`؛ `TaskListRepository`: `findByIdAndOwner` |
| ۱۱. حذف کار | `DeleteTaskCommand`: گرفتن تأیید، اعلام حذف یا انصراف | `TaskService.deleteTask`: مالکیت | `TaskRepository`: `findById`، `deleteById`؛ `TaskListRepository`: `findByIdAndOwner` |
| ۱۲. کارهای عقب‌افتاده | `ShowOverdueTasksCommand`: نمایش کارها همراه نام فهرست | `OverdueTaskService.overdueTasks`: انتخاب و مرتب‌سازی | `TaskListRepository`: `findByOwner`؛ `TaskRepository`: `findByListId` |

قرارداد کامل متدهای هر مخزن در Javadoc همان واسط نوشته شده است: [`UserRepository`](../src/main/java/ir/ac/aut/todo/repository/UserRepository.java)، [`TaskListRepository`](../src/main/java/ir/ac/aut/todo/repository/TaskListRepository.java) و [`TaskRepository`](../src/main/java/ir/ac/aut/todo/repository/TaskRepository.java).

</div>
