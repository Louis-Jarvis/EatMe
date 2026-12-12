"""Create food inventory."""

import sqlalchemy as sa
from alembic import op

revision = "0001_food"
down_revision = None
branch_labels = None
depends_on = None


def upgrade() -> None:
    op.create_table(
        "food",
        sa.Column("id", sa.Uuid(), primary_key=True),
        sa.Column("name", sa.String(), nullable=False),
        sa.Column("normalized_name", sa.String(), nullable=False),
        sa.Column("expiry_date", sa.Date(), nullable=False),
        sa.Column("quantity", sa.String(), nullable=True),
        sa.Column("is_opened", sa.Boolean(), nullable=True),
        sa.Column("storage_location", sa.String(), nullable=True),
        sa.Column("category", sa.String(), nullable=True),
        sa.Column("consumed_at", sa.DateTime(timezone=True), nullable=True),
    )
    op.create_index("ix_food_normalized_name", "food", ["normalized_name"])
    op.create_index("ix_food_expiry_date", "food", ["expiry_date"])


def downgrade() -> None:
    op.drop_table("food")
