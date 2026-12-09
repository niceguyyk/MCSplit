# Version branches

- Maintain each Minecraft target on its own branch named `fabric-<minecraft-version>`.
- Create a separate checkout and local release directory for every Minecraft target.
- Keep existing Minecraft targets and published releases intact when adding a port.
- Use release tags `v<mod-version>-mc<minecraft-version>` for new releases. Existing tags remain unchanged.
- Include the Minecraft version in all new release artifact names.
- Publish the complete source and tested release files to the matching branch and tag.
- Keep author `O_O`, the supplied icon, and the existing user controls.
- Do not add code comments.
