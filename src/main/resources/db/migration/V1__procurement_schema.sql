create sequence purchase_request_number_seq start with 1 increment by 1;

create table departments (
    id uuid primary key,
    code varchar(30) not null unique,
    name varchar(150) not null,
    description varchar(1000),
    active boolean not null,
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create table purchase_requests (
    id uuid primary key,
    request_number varchar(40) not null unique,
    title varchar(200) not null,
    description varchar(2000),
    business_justification varchar(2000) not null,
    department_id uuid not null references departments(id),
    cost_center_code varchar(50) not null,
    requester_name varchar(150) not null,
    requester_email varchar(254) not null,
    currency varchar(3) not null,
    estimated_total numeric(19,2) not null check (estimated_total >= 0),
    needed_by_date date not null,
    status varchar(20) not null check (status in ('DRAFT','SUBMITTED','APPROVED','REJECTED','ORDERED','COMPLETED','CANCELLED')),
    selected_supplier_id uuid,
    cancellation_reason varchar(1000),
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version bigint not null default 0
);

create table purchase_request_items (
    id uuid primary key,
    purchase_request_id uuid not null references purchase_requests(id) on delete cascade,
    description varchar(500) not null,
    category varchar(100) not null,
    quantity numeric(19,4) not null check (quantity > 0),
    unit varchar(30) not null,
    estimated_unit_price numeric(19,2) not null check (estimated_unit_price >= 0),
    estimated_total numeric(19,2) not null check (estimated_total >= 0),
    preferred_supplier_id uuid,
    notes varchar(1000)
);

create table approval_decisions (
    id uuid primary key,
    purchase_request_id uuid not null references purchase_requests(id) on delete cascade,
    approver_name varchar(150) not null,
    approver_email varchar(254) not null,
    decision varchar(20) not null check (decision in ('APPROVED','REJECTED')),
    reason varchar(1000),
    decided_at timestamptz not null
);

create table purchase_request_attachments (
    id uuid primary key,
    purchase_request_id uuid not null references purchase_requests(id) on delete cascade,
    original_file_name varchar(255) not null,
    object_name varchar(700) not null unique,
    content_type varchar(150) not null,
    size_bytes bigint not null check (size_bytes > 0),
    uploaded_by varchar(254) not null,
    uploaded_at timestamptz not null
);

create index idx_purchase_requests_status on purchase_requests(status);
create index idx_purchase_requests_department on purchase_requests(department_id);
create index idx_purchase_requests_created_at on purchase_requests(created_at desc);
create index idx_purchase_requests_supplier on purchase_requests(selected_supplier_id);
create index idx_purchase_request_items_request on purchase_request_items(purchase_request_id);
create index idx_approval_decisions_request on approval_decisions(purchase_request_id);
create index idx_attachments_request on purchase_request_attachments(purchase_request_id);
