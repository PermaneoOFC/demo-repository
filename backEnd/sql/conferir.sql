SELECT table_name,column_name,column_type,is_nullable,column_default,extra
FROM information_schema.columns WHERE table_schema=DATABASE() ORDER BY table_name,ordinal_position;

SELECT table_name,column_name,referenced_table_name,referenced_column_name
FROM information_schema.key_column_usage WHERE table_schema=DATABASE() ORDER BY table_name,constraint_name,ordinal_position;
