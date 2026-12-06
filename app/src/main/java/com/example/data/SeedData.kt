package com.example.data

/**
 * Bundled drawable keys used for pre-generated local editorial photography.
 */
object MediaAssetKeys {
    const val HERO_FOLKLORE = "drawable:img_hero_folklore"
    const val REGION_MOUNTAINS = "drawable:img_region_mountains"
    const val POLYPHONIC_CHOIR = "drawable:img_polyphonic_choir"
    const val FESTIVAL_STAGE = "drawable:img_festival_stage"
    const val EMBLEM = "drawable:ic_folklore_emblem"

    val selectableCovers = listOf(
        HERO_FOLKLORE to "ქართული ცეკვის სცენა",
        POLYPHONIC_CHOIR to "მრავალხმიანი გუნდი და საკრავები",
        REGION_MOUNTAINS to "კავკასიონის კოშკები",
        FESTIVAL_STAGE to "ფესტივალის საღამო"
    )
}

/**
 * Initial catalog structure:
 * - 12 authentic regions of Georgia with real cities/municipalities (Section 6)
 * - 14 folklore categories specified in the brief (Section 5)
 * - Explicitly labeled DEMO sample records (demoRecord = true) per Section 19 transparency policy.
 */
object SeedData {

    fun regions(): List<Pair<String, Region>> = listOf(
        "tbilisi" to Region(
            name = "თბილისი",
            shortDescription = "საქართველოს დედაქალაქი — პროფესიული, აკადემიური, საბავშვო და ქალაქური ფოლკლორის მთავარი კულტურული ცენტრი.",
            coverImage = MediaAssetKeys.FESTIVAL_STAGE,
            cities = listOf("თბილისი", "მთაწმინდა", "ვაკე", "საბურთალო", "დიდუბე", "ისანი", "გლდანი"),
            sortOrder = 1L,
            active = true
        ),
        "adjara" to Region(
            name = "აჭარა",
            shortDescription = "ზღვისპირა და მაღალმთიანი აჭარის ენერგიული ხორუმი, განდაგანა, ჭიბონი და უნიკალური მთის მელოდიები.",
            coverImage = MediaAssetKeys.HERO_FOLKLORE,
            cities = listOf("ბათუმი", "ქობულეთი", "ხელვაჩაური", "ქედა", "შუახევი", "ხულო"),
            sortOrder = 2L,
            active = true
        ),
        "guria" to Region(
            name = "გურია",
            shortDescription = "ქართული მრავალხმიანობის მწვერვალი — კრიმანჭული, გამყივანი, ჩონგური და ხასანბეგურას საგალობელ-სიმღერული სკოლა.",
            coverImage = MediaAssetKeys.POLYPHONIC_CHOIR,
            cities = listOf("ოზურგეთი", "ლანჩხუთი", "ჩოხატაური"),
            sortOrder = 3L,
            active = true
        ),
        "imereti" to Region(
            name = "იმერეთი",
            shortDescription = "დახვეწილი სუფრული და შრომის სიმღერები, ქალაქური ლირიკა და იმერული ქორეოგრაფიის სილაღე.",
            coverImage = MediaAssetKeys.FESTIVAL_STAGE,
            cities = listOf("ქუთაისი", "ზესტაფონი", "სამტრედია", "წყალტუბო", "ჭიათურა", "საჩხერე", "ბაღდათი", "ვანი", "თერჯოლა", "ხონი", "ტყიბული", "ხარაგაული"),
            sortOrder = 4L,
            active = true
        ),
        "samegrelo_zemo_svaneti" to Region(
            name = "სამეგრელო-ზემო სვანეთი",
            shortDescription = "მეგრული ჩონგურის ნაზი მელოდიები და ზემო სვანეთის არქაული ფერხულები, ჭუნირისა და ჩანგის ჰანგები.",
            coverImage = MediaAssetKeys.REGION_MOUNTAINS,
            cities = listOf("ზუგდიდი", "ფოთი", "სენაკი", "მარტვილი", "აბაშა", "ხობი", "ჩხოროწყუ", "წალენჯიხა", "მესტია"),
            sortOrder = 5L,
            active = true
        ),
        "racha_lechkhumi" to Region(
            name = "რაჭა-ლეჩხუმი და ქვემო სვანეთი",
            shortDescription = "გუდასტვირული მუსიკა, რაჭული ფერხული, ლეჩხუმური საფერხულო და ქვემო სვანეთის მთის ტრადიციები.",
            coverImage = MediaAssetKeys.REGION_MOUNTAINS,
            cities = listOf("ამბროლაური", "ონი", "ცაგერი", "ლენტეხი"),
            sortOrder = 6L,
            active = true
        ),
        "kakheti" to Region(
            name = "კახეთი",
            shortDescription = "გრძელი კახური სუფრული სიმღერები, ჩაკრულო, მრავალჟამიერი, დუდუკისა და ქართული ცეკვის სიდიადე.",
            coverImage = MediaAssetKeys.POLYPHONIC_CHOIR,
            cities = listOf("თელავი", "სიღნაღი", "გურჯაანი", "ყვარელი", "ლაგოდეხი", "საგარეჯო", "ახმეტა", "დედოფლისწყარო"),
            sortOrder = 7L,
            active = true
        ),
        "kvemo_kartli" to Region(
            name = "ქვემო ქართლი",
            shortDescription = "მრავალფეროვანი კულტურული მემკვიდრეობა, ქართლური საფერხულო, ხალხური საკრავები და თანამედროვე ანსამბლები.",
            coverImage = MediaAssetKeys.FESTIVAL_STAGE,
            cities = listOf("რუსთავი", "ბოლნისი", "მარნეული", "გარდაბანი", "თეთრიწყარო", "დმანისი", "წალკა"),
            sortOrder = 8L,
            active = true
        ),
        "shida_kartli" to Region(
            name = "შიდა ქართლი",
            shortDescription = "კლასიკური ცეკვა ქართულის სამშობლო, ეპიკური სიმღერები და ისტორიული საგალობლების ტრადიცია.",
            coverImage = MediaAssetKeys.HERO_FOLKLORE,
            cities = listOf("გორი", "კასპი", "ქარელი", "ხაშური"),
            sortOrder = 9L,
            active = true
        ),
        "mtskheta_mtianeti" to Region(
            name = "მცხეთა-მთიანეთი",
            shortDescription = "მთიულური, ხევსურული და ყაზბეგური საბრძოლო ცეკვები, ფანდური, ფშაური კაფია და მაღალმთის სულისკვეთება.",
            coverImage = MediaAssetKeys.REGION_MOUNTAINS,
            cities = listOf("მცხეთა", "დუშეთი", "თიანეთი", "სტეფანწმინდა"),
            sortOrder = 10L,
            active = true
        ),
        "samtskhe_javakheti" to Region(
            name = "სამცხე-ჯავახეთი",
            shortDescription = "მესხური საგალობლები, საფერხულო რიტმები, უძველესი ხალხური პოეზია და რეგიონული შემოქმედებითი ჯგუფები.",
            coverImage = MediaAssetKeys.REGION_MOUNTAINS,
            cities = listOf("ახალციხე", "ბორჯომი", "ადიგენი", "ასპინძა", "ახალქალაქი", "ნინოწმინდა"),
            sortOrder = 11L,
            active = true
        ),
        "abkhazia" to Region(
            name = "აფხაზეთი",
            shortDescription = "აფხაზური და ქართულ-აფხაზური ფოლკლორის უნიკალური სინთეზი — აფხაზური ცეკვა, სიმღერა და მემკვიდრეობა.",
            coverImage = MediaAssetKeys.HERO_FOLKLORE,
            cities = listOf("სოხუმი", "გაგრა", "გალი", "ოჩამჩირე", "გუდაუთა", "ტყვარჩელი"),
            sortOrder = 12L,
            active = true
        )
    )

    fun categories(): List<Pair<String, EnsembleCategory>> = listOf(
        "folk_dance" to EnsembleCategory(name = "ქართული ხალხური ცეკვის ანსამბლი", description = "ტრადიციული რეგიონული და საბრძოლო ცეკვები", iconKey = "dance", sortOrder = 1L),
        "choreographic" to EnsembleCategory(name = "ქორეოგრაფიული ანსამბლი", description = "სასცენო და აკადემიური ქორეოგრაფიული დადგმები", iconKey = "stage", sortOrder = 2L),
        "folklore" to EnsembleCategory(name = "ფოლკლორული ანსამბლი", description = "სიმღერის, ცეკვისა და ეთნოგრაფიული მემკვიდრეობის ერთობა", iconKey = "star", sortOrder = 3L),
        "folk_song" to EnsembleCategory(name = "ხალხური სიმღერის ანსამბლი", description = "ქართული მრავალხმიანი სასიმღერო კოლექტივები", iconKey = "music", sortOrder = 4L),
        "chant_choir" to EnsembleCategory(name = "საგალობლების გუნდი", description = "ტრადიციული ქართული საეკლესიო გალობა", iconKey = "choir", sortOrder = 5L),
        "folk_music" to EnsembleCategory(name = "ხალხური მუსიკის ჯგუფი", description = "ავთენტური ვოკალურ-ინსტრუმენტული ჯგუფები", iconKey = "album", sortOrder = 6L),
        "instrumental" to EnsembleCategory(name = "ინსტრუმენტული ანსამბლი", description = "ფანდური, ჩონგური, სალამური, დოლი, ჭიბონი, დუდუკი", iconKey = "instrument", sortOrder = 7L),
        "children" to EnsembleCategory(name = "ბავშვთა ანსამბლი", description = "საბავშვო ქორეოგრაფიული და სასიმღერო სტუდიები", iconKey = "child", sortOrder = 8L),
        "youth" to EnsembleCategory(name = "ახალგაზრდული ანსამბლი", description = "სტუდენტური და ახალგაზრდული შემოქმედებითი ჯგუფები", iconKey = "groups", sortOrder = 9L),
        "professional" to EnsembleCategory(name = "პროფესიული ანსამბლი", description = "სახელმწიფო და პროფესიული საკონცერტო კოლექტივები", iconKey = "verified", sortOrder = 10L),
        "amateur" to EnsembleCategory(name = "სამოყვარულო ანსამბლი", description = "ადგილობრივი და სათემო სამოყვარულო ჯგუფები", iconKey = "community", sortOrder = 11L),
        "ethnographic" to EnsembleCategory(name = "ეთნოგრაფიული ჯგუფი", description = "უძველესი რიტუალური და ავთენტური ნიმუშების მცველები", iconKey = "history", sortOrder = 12L),
        "regional_collective" to EnsembleCategory(name = "რეგიონული ფოლკლორული კოლექტივი", description = "მუნიციპალური და კუთხური ანსამბლები", iconKey = "map", sortOrder = 13L),
        "mixed_creative" to EnsembleCategory(name = "შერეული შემოქმედებითი ჯგუფი", description = "სინთეზური ფოლკლორულ-თანამედროვე პროექტები", iconKey = "palette", sortOrder = 14L)
    )

    fun demoEnsembles(ownerId: String): List<Pair<String, Ensemble>> = listOf(
        "demo_ens_kartli_dance" to Ensemble(
            name = "საცდელი ანსამბლი „იბერიის კვალი“ (დემო)",
            logoKey = MediaAssetKeys.EMBLEM,
            coverImage = MediaAssetKeys.HERO_FOLKLORE,
            galleryImages = listOf(MediaAssetKeys.HERO_FOLKLORE, MediaAssetKeys.FESTIVAL_STAGE, MediaAssetKeys.POLYPHONIC_CHOIR),
            shortDescription = "საცდელი ჩანაწერი: ქართული ხალხური ცეკვისა და სასცენო ქორეოგრაფიის სადემონსტრაციო პროფილი.",
            history = "ყურადღება: ეს არის საცდელი (დემო) ჩანაწერი პლატფორმის სტრუქტურის საჩვენებლად. რეალური ანსამბლის პროფილში აქ განთავსდება დაარსების ისტორია, რეპერტუარის ევოლუცია, საერთაშორისო გასტროლები და საარქივო ცნობები.",
            foundedYear = 1998L,
            regionId = "tbilisi",
            regionName = "თბილისი",
            city = "თბილისი",
            address = "საცდელი მისამართი №12, მთაწმინდა (დემო)",
            categoryId = "folk_dance",
            categoryName = "ქართული ხალხური ცეკვის ანსამბლი",
            leaderName = "საცდელი ხელმძღვანელი (დემო)",
            chiefChoreographer = "გიორგი მამულაშვილი (დემო)",
            choreographers = listOf("გიორგი მამულაშვილი (დემო)", "ნინო კობახიძე (დემო)"),
            musicalDirector = "დავით წერეთელი (დემო)",
            memberCount = 48L,
            ageGroups = listOf("ბავშვები (7–12)", "ახალგაზრდები (13–18)", "ძირითადი დასი (18+)"),
            contactPerson = "საკონტაქტო პირი (დემო)",
            contactPhone = "+995 500 00 00 01",
            contactEmail = "demo-tbilisi@example.ge",
            website = "https://example.ge",
            facebookUrl = "https://facebook.com",
            instagramUrl = "https://instagram.com",
            youtubeUrl = "https://youtube.com",
            videoLinks = listOf("https://www.youtube.com/watch?v=aqz-KE-bpKQ"),
            achievements = listOf("სადემონსტრაციო მიღწევა — რეგიონული კონცერტების სერია (დემო)", "სადემონსტრაციო რეპერტუარი: ქართული, ხორუმი, მთიულური (დემო)"),
            awards = listOf("საცდელი ჯილდო — ფესტივალის ლაურეატი (დემო)"),
            festivals = listOf("საცდელი ფესტივალი „თბილისის საღამოები“ (დემო)"),
            organizationId = "demo_org_tbilisi_center",
            popularityScore = 95L,
            publicationStatus = "published",
            verified = false,
            featured = true,
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_ens_guria_song" to Ensemble(
            name = "საცდელი გუნდი „ჰანგი“ (დემო)",
            logoKey = MediaAssetKeys.EMBLEM,
            coverImage = MediaAssetKeys.POLYPHONIC_CHOIR,
            galleryImages = listOf(MediaAssetKeys.POLYPHONIC_CHOIR, MediaAssetKeys.REGION_MOUNTAINS),
            shortDescription = "საცდელი ჩანაწერი: გურული მრავალხმიანი სიმღერისა და ტრადიციული საგალობლების დემო პროფილი.",
            history = "ყურადღება: ეს არის დემო ჩანაწერი. პლატფორმაზე გუნდის რეგისტრაციის შემდეგ, ადმინისტრაციის მიერ გადამოწმებული ისტორია, ლოტბარების ბიოგრაფიები და აუდიო-ვიდეო მასალა აქ გამოქვეყნდება.",
            foundedYear = 2006L,
            regionId = "guria",
            regionName = "გურია",
            city = "ოზურგეთი",
            address = "საცდელი მისამართი №4, ოზურგეთი (დემო)",
            categoryId = "folk_song",
            categoryName = "ხალხური სიმღერის ანსამბლი",
            leaderName = "ლევან დოლიძე (დემო)",
            chiefChoreographer = "—",
            choreographers = emptyList(),
            musicalDirector = "ლევან დოლიძე (დემო)",
            memberCount = 16L,
            ageGroups = listOf("ახალგაზრდები (16–25)", "უფროსი გუნდი (25+)"),
            contactPerson = "მარიამ გოგიტიძე (დემო)",
            contactPhone = "+995 500 00 00 02",
            contactEmail = "demo-guria@example.ge",
            videoLinks = listOf("https://www.youtube.com/watch?v=aqz-KE-bpKQ"),
            achievements = listOf("გურული კრიმანჭულის საარქივო ჩანაწერების დემო ნაკრები"),
            awards = listOf("საცდელი დიპლომი მრავალხმიანობის კატეგორიაში (დემო)"),
            festivals = listOf("საცდელი ფოლკლორული შეკრება „ოზურგეთი“ (დემო)"),
            organizationId = "demo_org_guria_house",
            popularityScore = 88L,
            publicationStatus = "published",
            verified = false,
            featured = true,
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_ens_svaneti_ethno" to Ensemble(
            name = "საცდელი ჯგუფი „კოშკები“ (დემო)",
            logoKey = MediaAssetKeys.EMBLEM,
            coverImage = MediaAssetKeys.REGION_MOUNTAINS,
            galleryImages = listOf(MediaAssetKeys.REGION_MOUNTAINS, MediaAssetKeys.POLYPHONIC_CHOIR),
            shortDescription = "საცდელი ჩანაწერი: ზემო სვანეთის ფერხულების, ჭუნირისა და ჩანგის სადემონსტრაციო პროფილი.",
            history = "დემო ჩანაწერი: წარმოადგენს ეთნოგრაფიული ჯგუფის ბარათისა და სრული პროფილის ნიმუშს. რეალური მონაცემები ემატება ანსამბლის წარმომადგენლის ან დადასტურებული წყაროს საფუძველზე.",
            foundedYear = 2012L,
            regionId = "samegrelo_zemo_svaneti",
            regionName = "სამეგრელო-ზემო სვანეთი",
            city = "მესტია",
            address = "საცდელი კულტურის სახლი, მესტია (დემო)",
            categoryId = "ethnographic",
            categoryName = "ეთნოგრაფიული ჯგუფი",
            leaderName = "თამარ გელოვანი (დემო)",
            chiefChoreographer = "ბექა ნიჟარაძე (დემო)",
            choreographers = listOf("ბექა ნიჟარაძე (დემო)"),
            musicalDirector = "თამარ გელოვანი (დემო)",
            memberCount = 22L,
            ageGroups = listOf("შერეული ასაკობრივი ჯგუფი"),
            contactPerson = "თამარ გელოვანი (დემო)",
            contactPhone = "+995 500 00 00 03",
            contactEmail = "demo-svaneti@example.ge",
            achievements = listOf("საცდელი ჩანაწერი — ჭუნირისა და ჩანგის სასწავლო სახელოსნო (დემო)"),
            awards = listOf("საცდელი მადლობის სიგელი (დემო)"),
            festivals = listOf("მაღალმთის ფოლკლორის დემო ფესტივალი"),
            popularityScore = 82L,
            publicationStatus = "published",
            verified = false,
            featured = true,
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_ens_adjara_youth" to Ensemble(
            name = "საცდელი სტუდია „ზღვის რიტმი“ (დემო)",
            logoKey = MediaAssetKeys.EMBLEM,
            coverImage = MediaAssetKeys.FESTIVAL_STAGE,
            galleryImages = listOf(MediaAssetKeys.FESTIVAL_STAGE, MediaAssetKeys.HERO_FOLKLORE),
            shortDescription = "საცდელი ჩანაწერი: აჭარის ახალგაზრდული ქორეოგრაფიული ანსამბლის დემო პროფილი.",
            history = "დემო ჩანაწერი ბათუმიდან — ნაჩვენებია რეგიონული და მუნიციპალური ფილტრაციის, ასევე ანსამბლის სრული ჩანართების სადემონსტრაციოდ.",
            foundedYear = 2018L,
            regionId = "adjara",
            regionName = "აჭარა",
            city = "ბათუმი",
            address = "საცდელი ქუჩა №8, ბათუმი (დემო)",
            categoryId = "youth",
            categoryName = "ახალგაზრდული ანსამბლი",
            leaderName = "ირაკლი ბერიძე (დემო)",
            chiefChoreographer = "ირაკლი ბერიძე (დემო)",
            choreographers = listOf("ირაკლი ბერიძე (დემო)"),
            musicalDirector = "ზურაბ აბაშიძე (დემო)",
            memberCount = 34L,
            ageGroups = listOf("ბავშვები (8–13)", "ახალგაზრდები (14–22)"),
            contactPerson = "ირაკლი ბერიძე (დემო)",
            contactPhone = "+995 500 00 00 04",
            contactEmail = "demo-adjara@example.ge",
            achievements = listOf("საცდელი საკონცერტო პროგრამა (დემო)"),
            festivals = listOf("შავი ზღვის საცდელი ფესტივალი (დემო)"),
            popularityScore = 76L,
            publicationStatus = "published",
            verified = false,
            featured = false,
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_ens_kakheti_poly" to Ensemble(
            name = "საცდელი ანსამბლი „ალაზნის ხმა“ (დემო)",
            logoKey = MediaAssetKeys.EMBLEM,
            coverImage = MediaAssetKeys.POLYPHONIC_CHOIR,
            galleryImages = listOf(MediaAssetKeys.POLYPHONIC_CHOIR, MediaAssetKeys.FESTIVAL_STAGE),
            shortDescription = "საცდელი ჩანაწერი: კახური სუფრული სიმღერისა და ინსტრუმენტული მუსიკის დემო კოლექტივი.",
            history = "დემო ჩანაწერი თელავიდან. შეგიძლიათ გააგზავნოთ „დაამატე ანსამბლი“ განაცხადი რეალური კოლექტივის დასამატებლად.",
            foundedYear = 2015L,
            regionId = "kakheti",
            regionName = "კახეთი",
            city = "თელავი",
            address = "საცდელი გამზირი №21, თელავი (დემო)",
            categoryId = "folklore",
            categoryName = "ფოლკლორული ანსამბლი",
            leaderName = "ნიკოლოზ ქავთარაძე (დემო)",
            musicalDirector = "ნიკოლოზ ქავთარაძე (დემო)",
            memberCount = 19L,
            ageGroups = listOf("უფროსი ასაკობრივი ჯგუფი"),
            contactPerson = "ნიკოლოზ ქავთარაძე (დემო)",
            contactPhone = "+995 500 00 00 05",
            contactEmail = "demo-kakheti@example.ge",
            popularityScore = 71L,
            publicationStatus = "published",
            verified = false,
            featured = false,
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_ens_imereti_kids" to Ensemble(
            name = "საცდელი ბავშვთა სტუდია „მერცხალი“ (დემო)",
            logoKey = MediaAssetKeys.EMBLEM,
            coverImage = MediaAssetKeys.HERO_FOLKLORE,
            galleryImages = listOf(MediaAssetKeys.HERO_FOLKLORE),
            shortDescription = "საცდელი ჩანაწერი: იმერეთის ბავშვთა ქორეოგრაფიული სტუდიის ნიმუში.",
            history = "დემო ჩანაწერი ქუთაისიდან — ასახავს ბავშვთა ანსამბლების კატეგორიის სტრუქტურას.",
            foundedYear = 2021L,
            regionId = "imereti",
            regionName = "იმერეთი",
            city = "ქუთაისი",
            address = "საცდელი მოედანი №3, ქუთაისი (დემო)",
            categoryId = "children",
            categoryName = "ბავშვთა ანსამბლი",
            leaderName = "ეკატერინე ლომიძე (დემო)",
            chiefChoreographer = "ეკატერინე ლომიძე (დემო)",
            choreographers = listOf("ეკატერინე ლომიძე (დემო)"),
            memberCount = 60L,
            ageGroups = listOf("5–8 წელი", "9–13 წელი"),
            contactPerson = "ეკატერინე ლომიძე (დემო)",
            contactPhone = "+995 500 00 00 06",
            contactEmail = "demo-imereti@example.ge",
            popularityScore = 69L,
            publicationStatus = "published",
            verified = false,
            featured = false,
            demoRecord = true,
            ownerId = ownerId
        )
    )

    fun demoChoreographers(ownerId: String): List<Pair<String, Choreographer>> = listOf(
        "demo_chor_giorgi" to Choreographer(
            fullName = "გიორგი მამულაშვილი (დემო)",
            photoUrl = MediaAssetKeys.HERO_FOLKLORE,
            specialty = "ქორეოგრაფი",
            biography = "საცდელი ბიოგრაფიული ჩანაწერი. რეალურ პროფილში განთავსდება განათლება, სასცენო გამოცდილება, დადგმული ცეკვები და საპატიო წოდებები.",
            workplace = "საცდელი კულტურის ცენტრი, თბილისი (დემო)",
            regionName = "თბილისი",
            city = "თბილისი",
            experienceYears = 18L,
            linkedEnsembles = listOf("საცდელი ანსამბლი „იბერიის კვალი“ (დემო)"),
            awards = listOf("საცდელი ჯილდო — წლის ქორეოგრაფიული დადგმა (დემო)"),
            galleryImages = listOf(MediaAssetKeys.HERO_FOLKLORE, MediaAssetKeys.FESTIVAL_STAGE),
            contactPublic = false,
            publicationStatus = "published",
            verified = false,
            featured = true,
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_chor_levan" to Choreographer(
            fullName = "ლევან დოლიძე (დემო)",
            photoUrl = MediaAssetKeys.POLYPHONIC_CHOIR,
            specialty = "ლოტბარი / მუსიკალური ხელმძღვანელი",
            biography = "საცდელი პროფილი ლოტბარისა და მუსიკალური ხელმძღვანელისთვის — ასახავს გურული მრავალხმიანობისა და საგალობლების მიმართულებას.",
            workplace = "საცდელი ფოლკლორის სახლი, ოზურგეთი (დემო)",
            regionName = "გურია",
            city = "ოზურგეთი",
            experienceYears = 14L,
            linkedEnsembles = listOf("საცდელი გუნდი „ჰანგი“ (დემო)"),
            awards = listOf("საცდელი მადლობის სიგელი (დემო)"),
            contactPublic = true,
            contactEmail = "demo-lotbari@example.ge",
            publicationStatus = "published",
            verified = false,
            featured = true,
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_chor_tamar" to Choreographer(
            fullName = "თამარ გელოვანი (დემო)",
            photoUrl = MediaAssetKeys.REGION_MOUNTAINS,
            specialty = "ფოლკლორისტი / მკვლევარი",
            biography = "საცდელი პროფილი ეთნომუსიკოლოგისა და ფოლკლორისტისთვის. მოიცავს საველე ექსპედიციებისა და რეგიონული არქივების ველებს.",
            workplace = "მესტიის საცდელი სახელოსნო (დემო)",
            regionName = "სამეგრელო-ზემო სვანეთი",
            city = "მესტია",
            experienceYears = 11L,
            linkedEnsembles = listOf("საცდელი ჯგუფი „კოშკები“ (დემო)"),
            contactPublic = false,
            publicationStatus = "published",
            verified = false,
            featured = true,
            demoRecord = true,
            ownerId = ownerId
        )
    )

    fun demoOrganizations(ownerId: String): List<Pair<String, Organization>> = listOf(
        "demo_org_tbilisi_center" to Organization(
            name = "თბილისის საცდელი ფოლკლორის ცენტრი (დემო)",
            organizationType = "ფოლკლორის ცენტრი",
            description = "სადემონსტრაციო ჩანაწერი: აჩვენებს კულტურული ცენტრის სრულ პროფილს, მისამართს, კონტაქტებსა და დაკავშირებულ ანსამბლებს.",
            regionName = "თბილისი",
            city = "თბილისი",
            address = "საცდელი გამზირი №45, თბილისი (დემო)",
            contactPhone = "+995 32 000 00 01",
            contactEmail = "demo-center@example.ge",
            website = "https://example.ge",
            coverImage = MediaAssetKeys.FESTIVAL_STAGE,
            linkedEnsembles = listOf("საცდელი ანსამბლი „იბერიის კვალი“ (დემო)"),
            publicationStatus = "published",
            verified = false,
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_org_guria_house" to Organization(
            name = "ოზურგეთის საცდელი ხელოვნების სკოლა (დემო)",
            organizationType = "ხელოვნების სკოლა",
            description = "სადემონსტრაციო ჩანაწერი: მუსიკალური, სასიმღერო და ქორეოგრაფიული განათლების საცდელი დაწესებულება.",
            regionName = "გურია",
            city = "ოზურგეთი",
            address = "საცდელი ქუჩა №9, ოზურგეთი (დემო)",
            contactPhone = "+995 49 000 00 02",
            contactEmail = "demo-school@example.ge",
            coverImage = MediaAssetKeys.POLYPHONIC_CHOIR,
            linkedEnsembles = listOf("საცდელი გუნდი „ჰანგი“ (დემო)"),
            publicationStatus = "published",
            verified = false,
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_org_festival_fund" to Organization(
            name = "კულტურული მემკვიდრეობის საცდელი ფონდი (დემო)",
            organizationType = "კულტურული ფონდი",
            description = "სადემონსტრაციო ჩანაწერი: ფესტივალების ორგანიზატორი და რეგიონული ექსპედიციების მხარდამჭერი ორგანიზაციის პროფილი.",
            regionName = "იმერეთი",
            city = "ქუთაისი",
            address = "საცდელი ქუჩა №15, ქუთაისი (დემო)",
            contactEmail = "demo-fund@example.ge",
            coverImage = MediaAssetKeys.REGION_MOUNTAINS,
            linkedEnsembles = listOf("საცდელი ბავშვთა სტუდია „მერცხალი“ (დემო)"),
            publicationStatus = "published",
            verified = false,
            demoRecord = true,
            ownerId = ownerId
        )
    )

    fun demoEvents(ownerId: String): List<Pair<String, FolkloreEvent>> = listOf(
        "demo_evt_tbilisi_fest" to FolkloreEvent(
            title = "ფოლკლორის ზამთრის გალა-საღამო (დემო)",
            eventType = "ფესტივალი",
            posterImage = MediaAssetKeys.FESTIVAL_STAGE,
            description = "საცდელი ღონისძიების აღწერა: რეგიონული ანსამბლების, მრავალხმიანი გუნდებისა და ქორეოგრაფიული კოლექტივების ერთობლივი სადემონსტრაციო საღამო.",
            eventDate = "2026-12-18",
            startTime = "19:00",
            endTime = "22:00",
            venue = "ძველი ციხის ეზოს სცენა (დემო)",
            regionName = "თბილისი",
            city = "თბილისი",
            organizer = "თბილისის საცდელი ფოლკლორის ცენტრი (დემო)",
            participatingEnsembles = listOf(
                "საცდელი ანსამბლი „იბერიის კვალი“ (დემო)",
                "საცდელი გუნდი „ჰანგი“ (დემო)"
            ),
            contactInfo = "+995 32 000 00 01 · demo-events@example.ge",
            registrationUrl = "https://example.ge",
            galleryImages = listOf(MediaAssetKeys.FESTIVAL_STAGE, MediaAssetKeys.HERO_FOLKLORE),
            videoLinks = listOf("https://www.youtube.com/watch?v=aqz-KE-bpKQ"),
            publicationStatus = "published",
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_evt_svaneti_workshop" to FolkloreEvent(
            title = "მრავალხმიანობისა და საკრავების მასტერკლასი (დემო)",
            eventType = "მასტერკლასი",
            posterImage = MediaAssetKeys.POLYPHONIC_CHOIR,
            description = "საცდელი ჩანაწერი: ღია სემინარი ფანდურის, ჩონგურის, ჭუნირისა და ტრადიციული ხმის დაყენების შესახებ.",
            eventDate = "2026-12-24",
            startTime = "14:00",
            endTime = "17:30",
            venue = "ოზურგეთის საცდელი დარბაზი (დემო)",
            regionName = "გურია",
            city = "ოზურგეთი",
            organizer = "ოზურგეთის საცდელი ხელოვნების სკოლა (დემო)",
            participatingEnsembles = listOf("საცდელი გუნდი „ჰანგი“ (დემო)"),
            contactInfo = "demo-school@example.ge",
            publicationStatus = "published",
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_evt_batumi_concert" to FolkloreEvent(
            title = "საახალწლო ქორეოგრაფიული კონცერტი (დემო)",
            eventType = "კონცერტი",
            posterImage = MediaAssetKeys.HERO_FOLKLORE,
            description = "საცდელი ღონისძიება ბათუმში — კალენდრისა და სიის ხედების, აგრეთვე რეგიონული ფილტრის სადემონსტრაციოდ.",
            eventDate = "2027-01-14",
            startTime = "18:30",
            endTime = "21:00",
            venue = "ბათუმის საცდელი სცენა (დემო)",
            regionName = "აჭარა",
            city = "ბათუმი",
            organizer = "კულტურული მემკვიდრეობის საცდელი ფონდი (დემო)",
            participatingEnsembles = listOf("საცდელი სტუდია „ზღვის რიტმი“ (დემო)"),
            contactInfo = "demo-adjara@example.ge",
            publicationStatus = "published",
            demoRecord = true,
            ownerId = ownerId
        )
    )

    fun demoMediaItems(ownerId: String): List<Pair<String, MediaItem>> = listOf(
        "demo_media_album_stage" to MediaItem(
            title = "ქართული ცეკვის სცენური კადრები (დემო ალბომი)",
            mediaType = "photo_album",
            category = "ცეკვა და სცენა",
            description = "საცდელი ფოტოისტორია: სრულ ეკრანზე ნახვისა და ფოტოალბომების სტრუქტურის ნიმუში.",
            coverImage = MediaAssetKeys.HERO_FOLKLORE,
            imageUrls = listOf(
                MediaAssetKeys.HERO_FOLKLORE,
                MediaAssetKeys.FESTIVAL_STAGE,
                MediaAssetKeys.POLYPHONIC_CHOIR
            ),
            linkedEnsembleName = "საცდელი ანსამბლი „იბერიის კვალი“ (დემო)",
            linkedEventTitle = "ფოლკლორის ზამთრის გალა-საღამო (დემო)",
            publicationStatus = "published",
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_media_album_svaneti" to MediaItem(
            title = "სვანეთის კოშკები და მთის ფოლკლორი (დემო ალბომი)",
            mediaType = "photo_album",
            category = "ფოტოისტორია",
            description = "საცდელი ვიზუალური ექსპედიცია მაღალმთიანი საქართველოს კულტურული ლანდშაფტიდან.",
            coverImage = MediaAssetKeys.REGION_MOUNTAINS,
            imageUrls = listOf(
                MediaAssetKeys.REGION_MOUNTAINS,
                MediaAssetKeys.POLYPHONIC_CHOIR
            ),
            linkedEnsembleName = "საცდელი ჯგუფი „კოშკები“ (დემო)",
            publicationStatus = "published",
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_media_video_1" to MediaItem(
            title = "საცდელი საკონცერტო ჩანაწერი — YouTube ჩაშენება (დემო)",
            mediaType = "video",
            category = "კონცერტები",
            description = "სადემონსტრაციო YouTube ვიდეობარათი. ადმინისტრატორსა და რედაქტორს შეუძლიათ ნებისმიერი რეალური YouTube ბმულის დამატება.",
            coverImage = MediaAssetKeys.POLYPHONIC_CHOIR,
            youtubeUrl = "https://www.youtube.com/watch?v=aqz-KE-bpKQ",
            linkedEnsembleName = "საცდელი გუნდი „ჰანგი“ (დემო)",
            linkedEventTitle = "ფოლკლორის ზამთრის გალა-საღამო (დემო)",
            publicationStatus = "published",
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_media_video_2" to MediaItem(
            title = "ფესტივალის საღამოს მიმოხილვა (დემო ვიდეო)",
            mediaType = "video",
            category = "ფესტივალები",
            description = "სადემონსტრაციო ვიდეო ბმული — შეგიძლიათ გახსნათ ჩაშენებულ პლეერში ან YouTube-ზე.",
            coverImage = MediaAssetKeys.FESTIVAL_STAGE,
            youtubeUrl = "https://www.youtube.com/watch?v=aqz-KE-bpKQ",
            linkedEventTitle = "ფოლკლორის ზამთრის გალა-საღამო (დემო)",
            publicationStatus = "published",
            demoRecord = true,
            ownerId = ownerId
        )
    )

    fun demoNews(ownerId: String): List<Pair<String, NewsArticle>> = listOf(
        "demo_news_launch" to NewsArticle(
            title = "იწყება ქართული ანსამბლების ერთიანი რეესტრის შევსება (დემო)",
            summary = "ანსამბლების წარმომადგენლებს უკვე შეუძლიათ გამოაგზავნონ ოფიციალური პროფილი დადასტურებისთვის.",
            body = "ეს არის საცდელი სტატია Folklore Georgia-ს ახალი ამბების სექციის სადემონსტრაციოდ.\n\nპლატფორმა შეიქმნა საქართველოს 12 რეგიონში მოქმედი ყველა ფოლკლორული, ქორეოგრაფიული, სასიმღერო, საგალობელთა და ინსტრუმენტული კოლექტივის ერთ სივრცეში გასაერთიანებლად.\n\nრეალური ანსამბლის დასამატებლად გამოიყენეთ ღილაკი „დაამატე ანსამბლი“. ადმინისტრაცია განიხილავს თითოეულ განაცხადს და დადასტურების შემდეგ გამოაქვეყნებს საჯარო კატალოგში.",
            tag = "პლატფორმა",
            coverImage = MediaAssetKeys.FESTIVAL_STAGE,
            publishedDate = "2026-12-06",
            publicationStatus = "published",
            demoRecord = true,
            ownerId = ownerId
        ),
        "demo_news_polyphony" to NewsArticle(
            title = "ქართული მრავალხმიანობის რეგიონული არქივირება (დემო)",
            summary = "როგორ ხდება რეგიონული გუნდების, ლოტბარებისა და ეთნოგრაფიული მასალების სისტემატიზაცია.",
            body = "საცდელი სტატია: Folklore Georgia აერთიანებს როგორც ანსამბლებს, ისე ლოტბარებს, ქორეოგრაფებს, მუსიკალურ ხელმძღვანელებსა და ფოლკლორისტებს. თითოეული ჩანაწერი შეიძლება შეივსოს დადასტურებული წყაროებით და შეიცავს მონაცემების შესწორების მოთხოვნის მექანიზმს.",
            tag = "მემკვიდრეობა",
            coverImage = MediaAssetKeys.POLYPHONIC_CHOIR,
            publishedDate = "2026-12-04",
            publicationStatus = "published",
            demoRecord = true,
            ownerId = ownerId
        )
    )
}
