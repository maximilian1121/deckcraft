import os
import requests
import json
import sys
import re

mr_pat = os.environ.get("RINTH_PAT")

if mr_pat is None:
	print("Please set the RINTH_PAT environment variable!")
	exit(-1)

if len(sys.argv) < 2:
	print("Please provide the version argument!")
	exit(-1)

version_arg = sys.argv[1]
version_path = os.path.join("build/libs", version_arg)

if not os.path.exists(version_path) or not os.path.isdir(version_path):
	print(f"Directory does not exist: {version_path}")
	exit(-1)

files = os.listdir(version_path)

class Version:
	def __init__(self, mod_version, loader, mc_version, main_jar, sources_jar):
		self.mod_version = mod_version
		accepted_loaders = ("fabric", "neoforge", "quilt", "forge")
		if loader not in accepted_loaders:
			raise ValueError(f"Loader {loader} is not an accepted loader! {accepted_loaders}")
		self.loader = loader
		self.mc_version = mc_version
		self.main_jar = main_jar
		self.sources_jar = sources_jar

	def get_version_number(self):
		return f"{self.mod_version}-{self.loader}+{self.mc_version}"

	def get_version_name(self):
		loader_display = self.loader.capitalize() if self.loader != "neoforge" else "NeoForge"
		return f"DeckCraft {self.mod_version} for {self.mc_version} on {loader_display}"


versions: list[Version] = []

for file in files:
	parts = re.split(r'[-,\+]', file.replace(".jar", ""))
	loader = parts[1]
	mc_version = parts[3]
	isSources = parts[len(parts) - 1] == "sources"
	if isSources:
		continue
	versions.append(Version(
		version_arg, loader, mc_version, file, file.replace(".jar", "-sources.jar")
	))

with open("CHANGELOG.md", "r", encoding="utf-8") as f:
	changelog = f.read()

PROJECT_ID = "bv7zM2tR"

for version in versions:
	version_metadata = {
		"name": version.get_version_name(),
		"version_number": version.get_version_number(),
		"changelog": changelog,
		"game_versions": [version.mc_version],
		"loaders": [version.loader],
		"version_type": "release",
		"project_id": PROJECT_ID,
		"file_parts": ["file_primary", "file_sources"],
		"primary_file": "file_primary",
		"file_types": {
			"file_sources": "sources-jar"
		},
		"featured": True,
		"dependencies": [
			{
				"project_id": "1eAoo2KR",
				"dependency_type": "required"
			}
		],
		"environment": "client_only"
	}

	primary_jar_path = os.path.join(version_path, version.main_jar)
	sources_jar_path = os.path.join(version_path, version.sources_jar)

	with open(primary_jar_path, "rb") as primary_stream, open(sources_jar_path, "rb") as sources_stream:

		multipart_payload = {
			"data": (None, json.dumps(version_metadata), "application/json"),

			"file_primary": (version.main_jar, primary_stream, "application/java-archive"),
			"file_sources": (version.sources_jar, sources_stream, "application/java-archive")
		}

		headers = {
			"Authorization": mr_pat
		}

		print(f"Uploading: {version.get_version_name()}...")

		response = requests.post(
			"https://api.modrinth.com/v2/version",
			headers=headers,
			files=multipart_payload
		)

		if response.status_code == 200:
			print(f" Successfully created version: {response.json().get('id')}")
		else:
			print(f" Error {response.status_code}: {response.text}")
