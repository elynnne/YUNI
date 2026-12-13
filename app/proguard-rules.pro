# YUNI / YeditepeKulup ProGuard kuralları.
# Release derlemesinde isMinifyEnabled = false olduğu için ek kural gerekmez.
# Firestore eşlemeleri elle (DocumentSnapshot -> model) yapıldığından yansıma (reflection) kuralı gerekmez.
-keepattributes Signature
-keepattributes *Annotation*
