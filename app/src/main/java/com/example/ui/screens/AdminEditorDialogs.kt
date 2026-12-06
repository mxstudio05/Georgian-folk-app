package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.Choreographer
import com.example.data.Ensemble
import com.example.data.EnsembleCategory
import com.example.data.FolkloreEvent
import com.example.data.MediaAssetKeys
import com.example.data.MediaItem
import com.example.data.NewsArticle
import com.example.data.Organization
import com.example.data.Region
import com.example.data.splitCommaList
import com.example.ui.components.copyPickedPhotoToAppStorage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnsembleEditorDialog(
    initial: Ensemble,
    regions: List<Region>,
    categories: List<EnsembleCategory>,
    onDismiss: () -> Unit,
    onSave: (Ensemble) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initial.name) }
    var selectedRegion by remember { mutableStateOf(regions.firstOrNull { it.id == initial.regionId } ?: regions.firstOrNull()) }
    var regionOpen by remember { mutableStateOf(false) }
    var city by remember { mutableStateOf(initial.city) }
    var address by remember { mutableStateOf(initial.address) }
    var selectedCat by remember { mutableStateOf(categories.firstOrNull { it.id == initial.categoryId } ?: categories.firstOrNull()) }
    var catOpen by remember { mutableStateOf(false) }
    var shortDesc by remember { mutableStateOf(initial.shortDescription) }
    var history by remember { mutableStateOf(initial.history) }
    var foundedYear by remember { mutableStateOf(initial.foundedYear.toString()) }
    var memberCount by remember { mutableStateOf(initial.memberCount.toString()) }
    var leader by remember { mutableStateOf(initial.leaderName) }
    var chiefChor by remember { mutableStateOf(initial.chiefChoreographer) }
    var musicDir by remember { mutableStateOf(initial.musicalDirector) }
    var phone by remember { mutableStateOf(initial.contactPhone) }
    var email by remember { mutableStateOf(initial.contactEmail) }
    var website by remember { mutableStateOf(initial.website) }
    var videos by remember { mutableStateOf(initial.videoLinks.joinToString(", ")) }
    var awards by remember { mutableStateOf(initial.awards.joinToString(", ")) }
    var coverImage by remember { mutableStateOf(initial.coverImage.ifBlank { MediaAssetKeys.HERO_FOLKLORE }) }
    var published by remember { mutableStateOf(initial.publicationStatus == "published") }
    var verified by remember { mutableStateOf(initial.verified) }
    var featured by remember { mutableStateOf(initial.featured) }
    var demoRecord by remember { mutableStateOf(initial.demoRecord) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { copyPickedPhotoToAppStorage(context, it)?.let { path -> coverImage = path } }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "ახალი ანსამბლი" else "ანსამბლის რედაქტირება") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("დასახელება *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (regions.isNotEmpty()) {
                    ExposedDropdownMenuBox(regionOpen, { regionOpen = it }) {
                        OutlinedTextField(
                            value = selectedRegion?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("რეგიონი") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(regionOpen) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(regionOpen, { regionOpen = false }) {
                            regions.forEach { r -> DropdownMenuItem(text = { Text(r.name) }, onClick = { selectedRegion = r; regionOpen = false }) }
                        }
                    }
                }
                OutlinedTextField(city, { city = it }, label = { Text("ქალაქი / მუნიციპალიტეტი") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(address, { address = it }, label = { Text("მისამართი") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (categories.isNotEmpty()) {
                    ExposedDropdownMenuBox(catOpen, { catOpen = it }) {
                        OutlinedTextField(
                            value = selectedCat?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("მიმართულება") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catOpen) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(catOpen, { catOpen = false }) {
                            categories.forEach { c -> DropdownMenuItem(text = { Text(c.name) }, onClick = { selectedCat = c; catOpen = false }) }
                        }
                    }
                }
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("მთავარი ფოტოს არჩევა გალერეიდან") }
                OutlinedTextField(coverImage, { coverImage = it }, label = { Text("ფოტოს URL ან გასაღები") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(shortDesc, { shortDesc = it }, label = { Text("მოკლე აღწერა") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(history, { history = it }, label = { Text("ისტორია") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(foundedYear, { foundedYear = it.filter(Char::isDigit).take(4) }, label = { Text("წელი") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(memberCount, { memberCount = it.filter(Char::isDigit).take(4) }, label = { Text("წევრები") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(leader, { leader = it }, label = { Text("ხელმძღვანელი") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(chiefChor, { chiefChor = it }, label = { Text("მთავარი ქორეოგრაფი") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(musicDir, { musicDir = it }, label = { Text("მუსიკალური ხელმძღვ.") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phone, { phone = it }, label = { Text("ტელეფონი") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(email, { email = it }, label = { Text("ელფოსტა") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(website, { website = it }, label = { Text("ვებგვერდი") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(videos, { videos = it }, label = { Text("YouTube ბმულები (მძიმით)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(awards, { awards = it }, label = { Text("ჯილდოები (მძიმით)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                ToggleRow("გამოქვეყნებული", published) { published = it }
                ToggleRow("დადასტურებული ნიშანი", verified) { verified = it }
                ToggleRow("გამორჩეული (მთავარზე)", featured) { featured = it }
                ToggleRow("დემო ჩანაწერი", demoRecord) { demoRecord = it }
            }
        },
        confirmButton = {
            Button(
                enabled = name.trim().length >= 2,
                onClick = {
                    onSave(
                        initial.copy(
                            name = name.trim(),
                            regionId = selectedRegion?.id ?: initial.regionId.ifBlank { "tbilisi" },
                            regionName = selectedRegion?.name ?: initial.regionName.ifBlank { "თბილისი" },
                            city = city.trim().ifBlank { selectedRegion?.name ?: "თბილისი" },
                            address = address.trim(),
                            categoryId = selectedCat?.id ?: initial.categoryId.ifBlank { "folklore" },
                            categoryName = selectedCat?.name ?: initial.categoryName.ifBlank { "ფოლკლორული ანსამბლი" },
                            coverImage = coverImage.trim().ifBlank { MediaAssetKeys.HERO_FOLKLORE },
                            shortDescription = shortDesc.trim(),
                            history = history.trim(),
                            foundedYear = foundedYear.toLongOrNull()?.coerceIn(1800L, 2030L) ?: 2000L,
                            memberCount = memberCount.toLongOrNull()?.coerceIn(0L, 5000L) ?: 0L,
                            leaderName = leader.trim(),
                            chiefChoreographer = chiefChor.trim(),
                            musicalDirector = musicDir.trim(),
                            contactPhone = phone.trim(),
                            contactEmail = email.trim(),
                            website = website.trim(),
                            videoLinks = splitCommaList(videos, 20),
                            awards = splitCommaList(awards, 40),
                            publicationStatus = if (published) "published" else "draft",
                            verified = verified,
                            featured = featured,
                            demoRecord = demoRecord
                        )
                    )
                }
            ) { Text("შენახვა") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("გაუქმება") } }
    )
}

@Composable
fun ChoreographerEditorDialog(initial: Choreographer, onDismiss: () -> Unit, onSave: (Choreographer) -> Unit) {
    var name by remember { mutableStateOf(initial.fullName) }
    var specialty by remember { mutableStateOf(initial.specialty.ifBlank { "ქორეოგრაფი" }) }
    var region by remember { mutableStateOf(initial.regionName.ifBlank { "თბილისი" }) }
    var city by remember { mutableStateOf(initial.city) }
    var workplace by remember { mutableStateOf(initial.workplace) }
    var years by remember { mutableStateOf(initial.experienceYears.toString()) }
    var bio by remember { mutableStateOf(initial.biography) }
    var linked by remember { mutableStateOf(initial.linkedEnsembles.joinToString(", ")) }
    var awards by remember { mutableStateOf(initial.awards.joinToString(", ")) }
    var contactPublic by remember { mutableStateOf(initial.contactPublic) }
    var email by remember { mutableStateOf(initial.contactEmail) }
    var phone by remember { mutableStateOf(initial.contactPhone) }
    var demo by remember { mutableStateOf(initial.demoRecord) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ქორეოგრაფი / ხელმძღვანელი") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("სახელი და გვარი *") }, singleLine = true)
                OutlinedTextField(specialty, { specialty = it }, label = { Text("მიმართულება (ქორეოგრაფი, ლოტბარი...)") }, singleLine = true)
                OutlinedTextField(region, { region = it }, label = { Text("რეგიონი") }, singleLine = true)
                OutlinedTextField(city, { city = it }, label = { Text("ქალაქი") }, singleLine = true)
                OutlinedTextField(workplace, { workplace = it }, label = { Text("სამუშაო ადგილი") }, singleLine = true)
                OutlinedTextField(years, { years = it.filter(Char::isDigit).take(2) }, label = { Text("გამოცდილება (წელი)") }, singleLine = true)
                OutlinedTextField(bio, { bio = it }, label = { Text("ბიოგრაფია") }, minLines = 2)
                OutlinedTextField(linked, { linked = it }, label = { Text("ანსამბლები (მძიმით)") }, singleLine = true)
                OutlinedTextField(awards, { awards = it }, label = { Text("ჯილდოები (მძიმით)") }, singleLine = true)
                ToggleRow("კონტაქტი საჯაროა", contactPublic) { contactPublic = it }
                if (contactPublic) {
                    OutlinedTextField(phone, { phone = it }, label = { Text("საჯარო ტელეფონი") }, singleLine = true)
                    OutlinedTextField(email, { email = it }, label = { Text("საჯარო ელფოსტა") }, singleLine = true)
                }
                ToggleRow("დემო ჩანაწერი", demo) { demo = it }
            }
        },
        confirmButton = {
            Button(enabled = name.trim().length >= 2, onClick = {
                onSave(
                    initial.copy(
                        fullName = name.trim(),
                        specialty = specialty.trim(),
                        regionName = region.trim(),
                        city = city.trim(),
                        workplace = workplace.trim(),
                        experienceYears = years.toLongOrNull() ?: 0L,
                        biography = bio.trim(),
                        linkedEnsembles = splitCommaList(linked, 20),
                        awards = splitCommaList(awards, 30),
                        contactPublic = contactPublic,
                        contactPhone = phone.trim(),
                        contactEmail = email.trim(),
                        demoRecord = demo
                    )
                )
            }) { Text("შენახვა") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("გაუქმება") } }
    )
}

@Composable
fun OrganizationEditorDialog(initial: Organization, onDismiss: () -> Unit, onSave: (Organization) -> Unit) {
    var name by remember { mutableStateOf(initial.name) }
    var type by remember { mutableStateOf(initial.organizationType.ifBlank { "კულტურის ცენტრი" }) }
    var region by remember { mutableStateOf(initial.regionName.ifBlank { "თბილისი" }) }
    var city by remember { mutableStateOf(initial.city.ifBlank { "თბილისი" }) }
    var address by remember { mutableStateOf(initial.address) }
    var desc by remember { mutableStateOf(initial.description) }
    var phone by remember { mutableStateOf(initial.contactPhone) }
    var email by remember { mutableStateOf(initial.contactEmail) }
    var website by remember { mutableStateOf(initial.website) }
    var linked by remember { mutableStateOf(initial.linkedEnsembles.joinToString(", ")) }
    var demo by remember { mutableStateOf(initial.demoRecord) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ორგანიზაცია / ცენტრი") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("დასახელება *") }, singleLine = true)
                OutlinedTextField(type, { type = it }, label = { Text("ტიპი (სკოლა, ფონდი, ცენტრი...)") }, singleLine = true)
                OutlinedTextField(region, { region = it }, label = { Text("რეგიონი") }, singleLine = true)
                OutlinedTextField(city, { city = it }, label = { Text("ქალაქი") }, singleLine = true)
                OutlinedTextField(address, { address = it }, label = { Text("მისამართი") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, label = { Text("აღწერა") }, minLines = 2)
                OutlinedTextField(phone, { phone = it }, label = { Text("ტელეფონი") }, singleLine = true)
                OutlinedTextField(email, { email = it }, label = { Text("ელფოსტა") }, singleLine = true)
                OutlinedTextField(website, { website = it }, label = { Text("ვებგვერდი") }, singleLine = true)
                OutlinedTextField(linked, { linked = it }, label = { Text("დაკავშირებული ანსამბლები") }, singleLine = true)
                ToggleRow("დემო ჩანაწერი", demo) { demo = it }
            }
        },
        confirmButton = {
            Button(enabled = name.trim().length >= 2, onClick = {
                onSave(
                    initial.copy(
                        name = name.trim(),
                        organizationType = type.trim(),
                        regionName = region.trim(),
                        city = city.trim(),
                        address = address.trim(),
                        description = desc.trim(),
                        contactPhone = phone.trim(),
                        contactEmail = email.trim(),
                        website = website.trim(),
                        linkedEnsembles = splitCommaList(linked, 30),
                        demoRecord = demo
                    )
                )
            }) { Text("შენახვა") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("გაუქმება") } }
    )
}

@Composable
fun EventEditorDialog(initial: FolkloreEvent, onDismiss: () -> Unit, onSave: (FolkloreEvent) -> Unit) {
    var title by remember { mutableStateOf(initial.title) }
    var type by remember { mutableStateOf(initial.eventType.ifBlank { "ფესტივალი" }) }
    var date by remember { mutableStateOf(initial.eventDate.ifBlank { "2026-12-28" }) }
    var start by remember { mutableStateOf(initial.startTime.ifBlank { "19:00" }) }
    var end by remember { mutableStateOf(initial.endTime) }
    var region by remember { mutableStateOf(initial.regionName.ifBlank { "თბილისი" }) }
    var city by remember { mutableStateOf(initial.city.ifBlank { "თბილისი" }) }
    var venue by remember { mutableStateOf(initial.venue) }
    var organizer by remember { mutableStateOf(initial.organizer) }
    var desc by remember { mutableStateOf(initial.description) }
    var participants by remember { mutableStateOf(initial.participatingEnsembles.joinToString(", ")) }
    var regUrl by remember { mutableStateOf(initial.registrationUrl) }
    var demo by remember { mutableStateOf(initial.demoRecord) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ღონისძიება / ფესტივალი") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("დასახელება *") }, singleLine = true)
                OutlinedTextField(type, { type = it }, label = { Text("ტიპი (ფესტივალი, კონცერტი...)") }, singleLine = true)
                OutlinedTextField(date, { date = it }, label = { Text("თარიღი (YYYY-MM-DD) *") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(start, { start = it }, label = { Text("დაწყება") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(end, { end = it }, label = { Text("დასრულება") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(region, { region = it }, label = { Text("რეგიონი") }, singleLine = true)
                OutlinedTextField(city, { city = it }, label = { Text("ქალაქი") }, singleLine = true)
                OutlinedTextField(venue, { venue = it }, label = { Text("ადგილი *") }, singleLine = true)
                OutlinedTextField(organizer, { organizer = it }, label = { Text("ორგანიზატორი") }, singleLine = true)
                OutlinedTextField(participants, { participants = it }, label = { Text("მონაწილე ანსამბლები (მძიმით)") }, singleLine = true)
                OutlinedTextField(regUrl, { regUrl = it }, label = { Text("ბილეთის / რეგისტრაციის ბმული") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, label = { Text("აღწერა") }, minLines = 2)
                ToggleRow("დემო ჩანაწერი", demo) { demo = it }
            }
        },
        confirmButton = {
            Button(enabled = title.trim().length >= 2 && date.trim().length >= 8, onClick = {
                onSave(
                    initial.copy(
                        title = title.trim(),
                        eventType = type.trim(),
                        eventDate = date.trim(),
                        startTime = start.trim(),
                        endTime = end.trim(),
                        regionName = region.trim(),
                        city = city.trim(),
                        venue = venue.trim().ifBlank { "მთავარი სცენა" },
                        organizer = organizer.trim(),
                        participatingEnsembles = splitCommaList(participants, 40),
                        registrationUrl = regUrl.trim(),
                        description = desc.trim(),
                        demoRecord = demo
                    )
                )
            }) { Text("შენახვა") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("გაუქმება") } }
    )
}

@Composable
fun MediaEditorDialog(initial: MediaItem, onDismiss: () -> Unit, onSave: (MediaItem) -> Unit) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial.title) }
    var isVideo by remember { mutableStateOf(initial.mediaType == "video") }
    var category by remember { mutableStateOf(initial.category.ifBlank { "ფესტივალები" }) }
    var desc by remember { mutableStateOf(initial.description) }
    var cover by remember { mutableStateOf(initial.coverImage.ifBlank { MediaAssetKeys.FESTIVAL_STAGE }) }
    var youtubeUrl by remember { mutableStateOf(initial.youtubeUrl) }
    var linkedEns by remember { mutableStateOf(initial.linkedEnsembleName) }
    var linkedEvt by remember { mutableStateOf(initial.linkedEventTitle) }
    var pickedImages by remember { mutableStateOf(initial.imageUrls) }
    var demo by remember { mutableStateOf(initial.demoRecord) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            copyPickedPhotoToAppStorage(context, it)?.let { path ->
                cover = path
                pickedImages = (pickedImages + path).distinct().take(30)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("მედია ჩანაწერი") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("სათაური *") }, singleLine = true)
                ToggleRow("YouTube ვიდეო (გამორთ.=ალბომი)", isVideo) { isVideo = it }
                OutlinedTextField(category, { category = it }, label = { Text("კატეგორია") }, singleLine = true)
                if (isVideo) {
                    OutlinedTextField(youtubeUrl, { youtubeUrl = it }, label = { Text("YouTube ბმული *") }, singleLine = true)
                }
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("ფოტოს დამატება Photo Picker-ით (${pickedImages.size})") }
                OutlinedTextField(cover, { cover = it }, label = { Text("ყდის ფოტო URL/გასაღები") }, singleLine = true)
                OutlinedTextField(linkedEns, { linkedEns = it }, label = { Text("დაკავშირებული ანსამბლი") }, singleLine = true)
                OutlinedTextField(linkedEvt, { linkedEvt = it }, label = { Text("დაკავშირებული ღონისძიება") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, label = { Text("აღწერა") }, minLines = 2)
                ToggleRow("დემო ჩანაწერი", demo) { demo = it }
            }
        },
        confirmButton = {
            Button(enabled = title.trim().length >= 2, onClick = {
                onSave(
                    initial.copy(
                        title = title.trim(),
                        mediaType = if (isVideo) "video" else "photo_album",
                        category = category.trim(),
                        description = desc.trim(),
                        coverImage = cover.trim(),
                        imageUrls = if (pickedImages.isEmpty()) listOf(cover.trim()) else pickedImages,
                        youtubeUrl = youtubeUrl.trim(),
                        linkedEnsembleName = linkedEns.trim(),
                        linkedEventTitle = linkedEvt.trim(),
                        demoRecord = demo
                    )
                )
            }) { Text("შენახვა") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("გაუქმება") } }
    )
}

@Composable
fun RegionEditorDialog(initial: Region, onDismiss: () -> Unit, onSave: (Region) -> Unit) {
    var name by remember { mutableStateOf(initial.name) }
    var desc by remember { mutableStateOf(initial.shortDescription) }
    var cities by remember { mutableStateOf(initial.cities.joinToString(", ")) }
    var active by remember { mutableStateOf(initial.active) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("რეგიონის რედაქტირება") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("რეგიონის სახელი *") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, label = { Text("მოკლე აღწერა *") }, minLines = 2)
                OutlinedTextField(cities, { cities = it }, label = { Text("ქალაქები/მუნიციპალიტეტები (მძიმით)") }, minLines = 2)
                ToggleRow("აქტიური", active) { active = it }
            }
        },
        confirmButton = {
            Button(enabled = name.trim().length >= 2 && desc.trim().isNotEmpty(), onClick = {
                onSave(initial.copy(name = name.trim(), shortDescription = desc.trim(), cities = splitCommaList(cities, 60), active = active))
            }) { Text("შენახვა") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("გაუქმება") } }
    )
}

@Composable
fun CategoryEditorDialog(initial: EnsembleCategory, onDismiss: () -> Unit, onSave: (EnsembleCategory) -> Unit) {
    var name by remember { mutableStateOf(initial.name) }
    var desc by remember { mutableStateOf(initial.description) }
    var active by remember { mutableStateOf(initial.active) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("კატეგორია / მიმართულება") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("დასახელება *") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, label = { Text("აღწერა") }, minLines = 2)
                ToggleRow("აქტიური", active) { active = it }
            }
        },
        confirmButton = {
            Button(enabled = name.trim().length >= 2, onClick = {
                onSave(initial.copy(name = name.trim(), description = desc.trim(), active = active))
            }) { Text("შენახვა") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("გაუქმება") } }
    )
}

@Composable
fun NewsEditorDialog(initial: NewsArticle, onDismiss: () -> Unit, onSave: (NewsArticle) -> Unit) {
    var title by remember { mutableStateOf(initial.title) }
    var tag by remember { mutableStateOf(initial.tag.ifBlank { "სიახლე" }) }
    var date by remember { mutableStateOf(initial.publishedDate.ifBlank { "2026-12-06" }) }
    var summary by remember { mutableStateOf(initial.summary) }
    var body by remember { mutableStateOf(initial.body) }
    var demo by remember { mutableStateOf(initial.demoRecord) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("სტატია / სიახლე") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("სათაური *") }, singleLine = true)
                OutlinedTextField(tag, { tag = it }, label = { Text("თეგი") }, singleLine = true)
                OutlinedTextField(date, { date = it }, label = { Text("თარიღი (YYYY-MM-DD)") }, singleLine = true)
                OutlinedTextField(summary, { summary = it }, label = { Text("მოკლე აღწერა *") }, minLines = 2)
                OutlinedTextField(body, { body = it }, label = { Text("სრული ტექსტი *") }, minLines = 4)
                ToggleRow("დემო ჩანაწერი", demo) { demo = it }
            }
        },
        confirmButton = {
            Button(enabled = title.trim().length >= 2 && summary.trim().length >= 2 && body.trim().length >= 5, onClick = {
                onSave(initial.copy(title = title.trim(), tag = tag.trim(), publishedDate = date.trim(), summary = summary.trim(), body = body.trim(), demoRecord = demo))
            }) { Text("შენახვა") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("გაუქმება") } }
    )
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
