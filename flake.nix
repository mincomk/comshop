{
  description = "kotlin-language-server wrapper — JDK 21 강제 (Java 25 호환성 우회)";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-26.05";
    flake-utils.url = "github:numtide/flake-utils";
  };

  outputs =
    {
      self,
      nixpkgs,
      flake-utils,
    }:
    flake-utils.lib.eachDefaultSystem (
      system:
      let
        pkgs = import nixpkgs {
          inherit system;
          config.allowUnfree = true;
        };
      in
      {
        # nix run .#  → JDK 21로 감싸진 kotlin-language-server
        packages.default = pkgs.kotlin-language-server.override {
          openjdk = pkgs.jdk21;
        };

        # nix develop
        devShells.default = pkgs.mkShell {
          packages = with pkgs; [
            jdk21
            kotlin
            (kotlin-language-server.override { openjdk = jdk21; })
          ];

          shellHook = ''
            echo "━━━ Kotlin LSP dev shell (JDK 21) ━━━"
            java -version 2>&1
            echo "kotlin-language-server → $(which kotlin-language-server)"
          '';
        };
      }
    );
}
