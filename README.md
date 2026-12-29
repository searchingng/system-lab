# system-lab

## Done
1. **Equals** and **hashCode**, contracts
2. **JUnit** testing (future codes also)
3. **Hmap** (Custom hash map) and comparing to **java.util.HashMap** with **jqwik** (property based testing)
4. **Thread safety** (lock with synchronized)
5. **Sharing Objects** & **visibility** (publication, escape, safe constructor, thread confinement, final & immutability). **Happens-before**(A, B) - A da bajarilgan hamma işlar B da körinadi (`volatile`, `lock`, `.join()`)
6. **Building blocks** (concurrent collections), blocking queue
7. **Explicit locks**, **Condition**, **synchronizers** for example **BlockingQueue** (ReentrantLock = 2 Conditions)

## Commentary

### HMap

**HMap** - bu asosiy xususiyatlari JDK'dagi **HashMap** bilan bir xil bölgan custom hash map.
U töliq JDK **HasMap** bilan bir xil implement qilinmagan. Ammo asosiy backend'i bir xil.

Testlar **HashMap** ustida yozilgandan keyin **HMap** ham şu testlardan ötgan. 
Şuningdek, asosiy `put`, `remove`, `get` metodlari **jqwik** bilan propert based test qilingan.

### BQueue

**BlockingQueue** - asosiy xususiyatlari: `put()` navbat töla bölsa joy böşaşini kutadi, `take()` navbat böş bölsa element kelişini kutadi.
Bitta **BlockingQueue** testini custom queue'lar uçun ham işlatiş kerak.

**BQueue** - **BlockingQueue** implementatsiyasini töliq qilmaslik uçun asosiy interfeys.
Bunda asosiy metodlar: `take()` va `put()`. Şuningdek testlar ham **BQueue** ustiga qurilgan.

**ArrayBQueue** - test dastlab şu class ustida yozilgan u JDK'dagi **ArrayBlockingQueue**'ni **BQueue**'ga moslaştiruvçi adapter.

**FailingQueue** - şu test xatoliklarni uşlaşi uçun işlatilgan thread-unsafe adapter (**ArrayDequeue** adapteri).

**SimpleBQueue** - thread-safe BQueue implementatsiyasi. **intrinsic lock** + `wait()`/`notifyAll()` işlatilgan va queue'ni bundanda optimalroq qiliş mumkin! intrinsic lock'da bitta consumer queue (bizni işlayotgan queue emas, lock'ning xususiyati) böladi va u put va take'da `notifyAll()` qilişga majbur. Şu sababdan u optimal yeçim emas!

**CustomArrayBQueue** - Bu ham custom thread-safe BQueue implementatsiyasi. Bunda **ReentrantLock** + **Conditions** foydalanilgan. Bunda **notFull** va **notEmpty** alohida **Condition**'lar bölib, put uçun kutayotgan va take uçun kutayotga thread'lar alohida navbatda turadi. Şuning uçun bu yerda hamma thread'larni bezovta qilmasdan faqat bitta condition queue'sini uyğotiş va kutiş yetarli `awati()`/`signal()`

### Boshqa util'lar va testlar

Örganiş jarayonida tuşunçalarni amaliyotda sinab köriş uçun bir martalik mayda testlar ham yozilgan. Bunda şunçaki muqarrar feature'larning test orqali sinovi bölgan.