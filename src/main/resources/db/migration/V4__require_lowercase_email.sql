alter table customers add constraint customers_email_lowercase
check (email=lower(email));