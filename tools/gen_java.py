# -*- coding: utf-8 -*-
"""从 01_schema.sql 生成 51 个实体与 Mapper，避免手工重复。"""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
schema = (ROOT / "sql" / "01_schema.sql").read_text(encoding="utf-8")
ENTITY = ROOT / "backend" / "yz-domain" / "src" / "main" / "java" / "com" / "zhuzhou" / "yun" / "domain" / "entity"
MAPPER = ROOT / "backend" / "yz-domain" / "src" / "main" / "java" / "com" / "zhuzhou" / "yun" / "domain" / "mapper"
ENTITY.mkdir(parents=True, exist_ok=True)
MAPPER.mkdir(parents=True, exist_ok=True)

TYPE_MAP = {
    "bigint": "Long", "int": "Integer", "tinyint": "Integer", "smallint": "Integer",
    "varchar": "String", "text": "String", "mediumtext": "String", "longtext": "String",
    "decimal": "BigDecimal", "datetime": "LocalDateTime", "date": "LocalDate", "time": "LocalTime",
}


def camel(s: str) -> str:
    parts = s.split("_")
    return parts[0] + "".join(p.capitalize() for p in parts[1:])


def pascal(s: str) -> str:
    return "".join(p.capitalize() for p in s.split("_"))


def java_type(sqltype: str) -> str:
    base = sqltype.split("(")[0].lower()
    return TYPE_MAP.get(base, "String")


count = 0
for m in re.finditer(r"CREATE TABLE `(\w+)` \((.*?)\n\) ENGINE", schema, re.S):
    table, body = m.group(1), m.group(2)
    columns = []
    for line in body.splitlines():
        line = line.strip()
        cm = re.match(r"`?(\w+)`?\s+([a-z]+)(?:\([^)]*\))?[^,]*COMMENT\s+'([^']*)'", line)
        if not cm:
            continue
        name, sqltype, comment = cm.groups()
        columns.append((name, java_type(sqltype), comment))
    cls = pascal(table)
    imports = set()
    for _, jt, _ in columns:
        if jt == "BigDecimal":
            imports.add("java.math.BigDecimal")
        elif jt == "LocalDateTime":
            imports.add("java.time.LocalDateTime")
        elif jt == "LocalDate":
            imports.add("java.time.LocalDate")
        elif jt == "LocalTime":
            imports.add("java.time.LocalTime")
    fields = []
    for name, jt, comment in columns:
        annotations = []
        if name == "id":
            annotations.append("    @TableId(value = \"id\", type = IdType.AUTO)")
        elif name == "deleted":
            annotations.append("    @TableLogic")
        annotations.append(f"    @TableField(\"{name}\")")
        fields.append("\n".join(annotations) + f"\n    private {jt} {camel(name)}; // {comment}")
    imports_text = "\n".join(f"import {i};" for i in sorted(imports))
    entity = f"""package com.zhuzhou.yun.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
{imports_text}

/** {table} 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("{table}")
public class {cls} {{
{chr(10).join(fields)}
}}
"""
    (ENTITY / f"{cls}.java").write_text(entity, encoding="utf-8")
    mapper = f"""package com.zhuzhou.yun.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhuzhou.yun.domain.entity.{cls};
import org.apache.ibatis.annotations.Mapper;

/** {table} Mapper（由工具生成） */
@Mapper
public interface {cls}Mapper extends BaseMapper<{cls}> {{
}}
"""
    (MAPPER / f"{cls}Mapper.java").write_text(mapper, encoding="utf-8")
    count += 1

print(f"generated {count} entities and mappers")
