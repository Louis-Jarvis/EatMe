from alembic import context
from eatme_backend.db import Base, DatabaseSettings
from eatme_backend.food import Food  # noqa: F401
from sqlalchemy import create_engine, pool

database_url = str(DatabaseSettings().database_url)

if context.is_offline_mode():
    context.configure(
        url=database_url,
        target_metadata=Base.metadata,
        literal_binds=True,
        dialect_opts={"paramstyle": "named"},
    )
    with context.begin_transaction():
        context.run_migrations()
else:
    engine = create_engine(database_url, poolclass=pool.NullPool)
    with engine.connect() as connection:
        context.configure(connection=connection, target_metadata=Base.metadata)
        with context.begin_transaction():
            context.run_migrations()
