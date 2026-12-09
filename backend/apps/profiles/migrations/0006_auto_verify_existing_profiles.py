from django.db import migrations

def verify_existing_profiles(apps, schema_editor):
    RiderProfile = apps.get_model('profiles', 'RiderProfile')
    RiderProfile.objects.all().update(email_verified=True)

class Migration(migrations.Migration):

    dependencies = [
        ('profiles', '0005_riderprofile_email_verified'),
    ]

    operations = [
        migrations.RunPython(verify_existing_profiles, reverse_code=migrations.RunPython.noop),
    ]
