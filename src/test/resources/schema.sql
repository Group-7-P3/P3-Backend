CREATE TYPE "public"."invoice_type" AS ENUM('sent', 'paid');
CREATE TYPE "public"."log_type" AS ENUM('create_endUser', 'update_endUser', 'update_product', 'create_staff', 'update_staff', 'create_subscription', 'update_subscription', 'ran_query', 'changed_password', 'changed_email', 'create_product_group');
CREATE TYPE "public"."product_status" AS ENUM('inactive', 'active');
CREATE TYPE "public"."severity_type" AS ENUM('minor', 'medium', 'major', 'critical');
CREATE TYPE "public"."subscription_type" AS ENUM('home', 'home+', 'pro', 'pro+');
CREATE TABLE "activity" (
        "activity" text NOT NULL,
        "time" timestamp with time zone DEFAULT now() NOT NULL,
        "seconds" integer DEFAULT 0 NOT NULL,
        "managed_by" text DEFAULT 'INNOVAID' NOT NULL,
        CONSTRAINT "activity_activity_time_pk" PRIMARY KEY("activity","time")
);

CREATE TABLE "user" (
        "id" serial PRIMARY KEY NOT NULL,
        "managed_by" text DEFAULT 'INNOVAID' NOT NULL,
        "created_at" timestamp with time zone DEFAULT now() NOT NULL,
        "updated_at" timestamp with time zone DEFAULT now() NOT NULL,
        "archived" boolean DEFAULT false NOT NULL
);

CREATE TABLE "group" (
        "name" text PRIMARY KEY NOT NULL
);

CREATE TABLE "invoice" (
        "id" serial PRIMARY KEY NOT NULL,
        "status" "invoice_type" NOT NULL,
        "created_at" timestamp with time zone DEFAULT now() NOT NULL,
        "license_key" varchar NOT NULL
);

CREATE TABLE "log" (
        "id" serial PRIMARY KEY NOT NULL,
        "by" text NOT NULL,
        "group" text NOT NULL,
        "severity" "severity_type" DEFAULT 'minor' NOT NULL,
        "type" "log_type" NOT NULL,
        "message" text,
        "created_at" timestamp with time zone DEFAULT now() NOT NULL
);

CREATE TABLE "product" (
        "serial_number" integer PRIMARY KEY NOT NULL,
        "status" "product_status" DEFAULT 'inactive' NOT NULL,
        "created_at" timestamp with time zone DEFAULT now() NOT NULL,
        "updated_at" timestamp with time zone DEFAULT now() NOT NULL,
        "archived" boolean DEFAULT false NOT NULL
);

CREATE TABLE "product_type" (
        "id" integer PRIMARY KEY NOT NULL,
        "type" text NOT NULL
);

CREATE TABLE "subscription" (
        "id" serial PRIMARY KEY NOT NULL,
        "license_key" varchar(19) DEFAULT UPPER(regexp_replace(substr(replace(gen_random_uuid()::text, '-', ''), 1, 16), '(.{4})(?!$)', '\1-', 'g')) NOT NULL,
        "end_user_id" integer NOT NULL,
        "customer_id" integer NOT NULL,
        "type" "subscription_type" DEFAULT 'home' NOT NULL,
        "created_at" timestamp with time zone DEFAULT now() NOT NULL,
        "updated_at" timestamp with time zone DEFAULT now() NOT NULL,
        "expires_at" date,
        "auto_renew" boolean DEFAULT false NOT NULL,
        "payment_provider" text,
        "external_payment_reference" text,
        "archived" boolean DEFAULT false NOT NULL,
        CONSTRAINT "subscription_license_key_unique" UNIQUE("license_key"),
        CONSTRAINT "subscription_plus_requires_expiration" CHECK ("subscription"."type" NOT IN ('home+', 'pro+') OR "subscription"."expires_at" IS NOT NULL)
);

CREATE TABLE "subscription_to_product" (
        "license_key" varchar NOT NULL,
        "serial_number" integer NOT NULL,
        CONSTRAINT "subscription_to_product_license_key_serial_number_pk" PRIMARY KEY("license_key","serial_number")
);

CREATE TABLE "account" (
        "id" text PRIMARY KEY NOT NULL,
        "account_id" text NOT NULL,
        "provider_id" text NOT NULL,
        "user_id" text NOT NULL,
        "access_token" text,
        "refresh_token" text,
        "id_token" text,
        "access_token_expires_at" timestamp,
        "refresh_token_expires_at" timestamp,
        "scope" text,
        "password" text,
        "created_at" timestamp DEFAULT now() NOT NULL,
        "updated_at" timestamp NOT NULL
);

CREATE TABLE "session" (
        "id" text PRIMARY KEY NOT NULL,
        "expires_at" timestamp NOT NULL,
        "token" text NOT NULL,
        "created_at" timestamp DEFAULT now() NOT NULL,
        "updated_at" timestamp NOT NULL,
        "ip_address" text,
        "user_agent" text,
        "user_id" text NOT NULL,
        "impersonated_by" text,
        CONSTRAINT "session_token_unique" UNIQUE("token")
);

CREATE TABLE "staff" (
        "id" text PRIMARY KEY NOT NULL,
        "name" text NOT NULL,
        "email" text NOT NULL,
        "email_verified" boolean DEFAULT false NOT NULL,
        "image" text,
        "created_at" timestamp DEFAULT now() NOT NULL,
        "updated_at" timestamp DEFAULT now() NOT NULL,
        "role" text,
        "banned" boolean DEFAULT false,
        "ban_reason" text,
        "ban_expires" timestamp,
        "group" text NOT NULL,
        CONSTRAINT "staff_email_unique" UNIQUE("email")
);

CREATE TABLE "verification" (
        "id" text PRIMARY KEY NOT NULL,
        "identifier" text NOT NULL,
        "value" text NOT NULL,
        "expires_at" timestamp NOT NULL,
        "created_at" timestamp DEFAULT now() NOT NULL,
        "updated_at" timestamp DEFAULT now() NOT NULL
);

ALTER TABLE "activity" ADD CONSTRAINT "activity_managed_by_group_name_fk" FOREIGN KEY ("managed_by") REFERENCES "public"."group"("name") ON DELETE no action ON UPDATE no action;
ALTER TABLE "user" ADD CONSTRAINT "user_managed_by_group_name_fk" FOREIGN KEY ("managed_by") REFERENCES "public"."group"("name") ON DELETE no action ON UPDATE no action;
ALTER TABLE "invoice" ADD CONSTRAINT "invoice_license_key_subscription_license_key_fk" FOREIGN KEY ("license_key") REFERENCES "public"."subscription"("license_key") ON DELETE cascade ON UPDATE no action;
ALTER TABLE "log" ADD CONSTRAINT "log_group_group_name_fk" FOREIGN KEY ("group") REFERENCES "public"."group"("name") ON DELETE no action ON UPDATE no action;
ALTER TABLE "subscription" ADD CONSTRAINT "subscription_end_user_id_user_id_fk" FOREIGN KEY ("end_user_id") REFERENCES "public"."user"("id") ON DELETE cascade ON UPDATE cascade;
ALTER TABLE "subscription_to_product" ADD CONSTRAINT "subscription_to_product_license_key_subscription_license_key_fk" FOREIGN KEY ("license_key") REFERENCES "public"."subscription"("license_key") ON DELETE cascade ON UPDATE no action;
ALTER TABLE "subscription_to_product" ADD CONSTRAINT "subscription_to_product_serial_number_product_serial_number_fk" FOREIGN KEY ("serial_number") REFERENCES "public"."product"("serial_number") ON DELETE cascade ON UPDATE no action;
ALTER TABLE "account" ADD CONSTRAINT "account_user_id_staff_id_fk" FOREIGN KEY ("user_id") REFERENCES "public"."staff"("id") ON DELETE cascade ON UPDATE no action;
ALTER TABLE "session" ADD CONSTRAINT "session_user_id_staff_id_fk" FOREIGN KEY ("user_id") REFERENCES "public"."staff"("id") ON DELETE cascade ON UPDATE no action;
CREATE INDEX "user_managed_by_idx" ON "user" USING btree ("managed_by");
CREATE INDEX "subscription_user_id_idx" ON "subscription" USING btree ("end_user_id");
CREATE INDEX "subscription_to_product_serial_number_idx" ON "subscription_to_product" USING btree ("serial_number");
CREATE INDEX "account_userId_idx" ON "account" USING btree ("user_id");
CREATE INDEX "session_userId_idx" ON "session" USING btree ("user_id");
CREATE INDEX "verification_identifier_idx" ON "verification" USING btree ("identifier");